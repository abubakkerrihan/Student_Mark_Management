
const API = '/api/v1/marks';

const $ = id => document.getElementById(id);

const modal = new bootstrap.Modal($('markModal'));

const ALLOWED_SUBJECTS = [
    'Mathematics',
    'Physics',
    'Chemistry',
    'Computer Science',
    'English',
    'Biology'
];

const NAME_REGEX =
    /^[\p{L}\p{M}]+(?:[ .'-][\p{L}\p{M}]+)*$/u;

const today = new Date().toLocaleDateString('en-CA');

$('examDate').max = today;

let currentView = {
    url: API,
    title: 'All Student Records'
};

// API REQUEST
async function request(url, options = {}) {

    const response = await fetch(url, {
        ...options,
        headers: {
            ...(options.body
                ? { 'Content-Type': 'application/json' }
                : {}),
            ...options.headers
        }
    });

    if (!response.ok) {

        const error = await response.json().catch(() => ({}));

        throw new Error(
            error.message || `Request failed (${response.status})`
        );
    }

    return response.status === 204 ? null : response.json();
}

// ALERT MESSAGE
function showAlert(message, type = 'success') {

    const box = $('alertBox');

    box.className = `alert alert-${type}`;
    box.textContent = message;

    clearTimeout(showAlert.timer);

    showAlert.timer = setTimeout(() => {
        box.classList.add('d-none');
    }, 4000);
}

// SAFE HTML
function escapeHtml(value) {

    const div = document.createElement('div');

    div.textContent = value ?? '';

    return div.innerHTML;
}

// RESULT BADGE
function resultBadge(marks) {

    if (marks >= 75) {
        return '<span class="badge text-bg-success">Distinction</span>';
    }

    if (marks >= 40) {
        return '<span class="badge text-bg-primary">Pass</span>';
    }

    return '<span class="badge text-bg-danger">Fail</span>';
}

// UPDATE DASHBOARD STATISTICS
function updateStatistics(records) {

    $('totalRecords').textContent = records.length;

    $('passedRecords').textContent =
        records.filter(r => Number(r.marks) >= 40).length;

    $('failedRecords').textContent =
        records.filter(r => Number(r.marks) < 40).length;
}

// DISPLAY TABLE
function renderTable(records) {

    if (!Array.isArray(records)) {
        throw new Error('Invalid data received from server');
    }

    updateStatistics(records);

    if (records.length === 0) {

        $('marksBody').innerHTML = `
            <tr>
                <td colspan="7" class="empty-state">
                    No student records found.
                </td>
            </tr>
        `;

        return;
    }

    $('marksBody').innerHTML = records.map(r => `

        <tr>
            <td>#${escapeHtml(r.studentId)}</td>
            <td>${escapeHtml(r.studentName)}</td>
            <td>${escapeHtml(r.subject)}</td>
            <td><strong>${escapeHtml(r.marks)}</strong> / 100</td>
            <td>${resultBadge(Number(r.marks))}</td>
            <td>${escapeHtml(r.examDate)}</td>

            <td>
                <button class="btn btn-sm btn-warning"
                        data-action="edit"
                        data-id="${encodeURIComponent(r.studentId)}">
                    Edit
                </button>

                <button class="btn btn-sm btn-danger"
                        data-action="delete"
                        data-id="${encodeURIComponent(r.studentId)}">
                    Delete
                </button>
            </td>
        </tr>

    `).join('');
}

// LOAD RECORDS
async function loadView(view) {

    $('marksBody').innerHTML = `
        <tr>
            <td colspan="7" class="empty-state">
                Loading records...
            </td>
        </tr>
    `;

    try {

        const records = await request(view.url);

        currentView = view;

        $('tableTitle').textContent =
            `${view.title} (${records.length})`;

        renderTable(records);

    } catch (error) {

        $('marksBody').innerHTML = `
            <tr>
                <td colspan="7" class="empty-state">
                    Unable to load records. Please try again.
                </td>
            </tr>
        `;

        showAlert(error.message, 'danger');
    }
}

// DISPLAY FORM ERROR
function showFormError(message) {

    $('formError').textContent = message;
    $('formError').classList.remove('d-none');
}

// OPEN ADD / EDIT MODAL
function openModal(record = null) {

    $('markForm').reset();

    $('formError').classList.add('d-none');

    $('studentId').value =
        record ? record.studentId : '';

    $('modalTitle').textContent =
        record ? 'Edit Student Record' : 'Add New Record';

    if (record) {

        $('studentName').value = record.studentName;
        $('subject').value = record.subject;
        $('marks').value = record.marks;
        $('examDate').value = record.examDate;
    }

    modal.show();
}

// ADD OR UPDATE RECORD
$('markForm').addEventListener('submit', async event => {

    event.preventDefault();

    $('formError').classList.add('d-none');

    const id = $('studentId').value;

    const name = $('studentName').value
        .trim()
        .replace(/\s+/g, ' ');

    const subject = $('subject').value;
    const marksInput = $('marks').value;
    const date = $('examDate').value;

    const marks = Number(marksInput);

    // NAME VALIDATION
    if (!name) {
        showFormError('Student name is required.');
        return;
    }

    if (name.length > 100) {
        showFormError('Student name cannot exceed 100 characters.');
        return;
    }

    if (!NAME_REGEX.test(name)) {
        showFormError(
            'Enter a valid name without numbers or special symbols.'
        );
        return;
    }

    // SUBJECT VALIDATION
    if (!ALLOWED_SUBJECTS.includes(subject)) {
        showFormError('Please select a valid subject.');
        return;
    }

    // MARKS VALIDATION
    if (
        marksInput === '' ||
        !Number.isInteger(marks) ||
        marks < 0 ||
        marks > 100
    ) {
        showFormError(
            'Marks must be a whole number between 0 and 100.'
        );
        return;
    }

    // DATE VALIDATION
    if (!date) {
        showFormError('Examination date is required.');
        return;
    }

    if (date > today) {
        showFormError(
            'Future examination dates are not allowed.'
        );
        return;
    }

    const body = {
        studentName: name,
        subject: subject,
        marks: marks,
        examDate: date
    };

    const saveBtn = $('saveBtn');

    saveBtn.disabled = true;
    saveBtn.textContent = 'Saving...';

    try {

        await request(
            id ? `${API}/${encodeURIComponent(id)}` : API,
            {
                method: id ? 'PUT' : 'POST',
                body: JSON.stringify(body)
            }
        );

        modal.hide();

        showAlert(
            id
                ? 'Student record updated successfully!'
                : 'Student record added successfully!'
        );

        await loadView(currentView);

    } catch (error) {

        showFormError(error.message);

    } finally {

        saveBtn.disabled = false;
        saveBtn.textContent = 'Save Record';
    }
});

// EDIT AND DELETE
$('marksBody').addEventListener('click', async event => {

    const button = event.target.closest('button[data-action]');

    if (!button) return;

    const id = button.dataset.id;
    const action = button.dataset.action;

    try {

        if (action === 'edit') {

            const record = await request(`${API}/${id}`);

            openModal(record);

        } else if (action === 'delete') {

            if (!confirm(`Delete student record ${id}?`)) {
                return;
            }

            await request(`${API}/${id}`, {
                method: 'DELETE'
            });

            showAlert('Student record deleted successfully!');

            await loadView(currentView);
        }

    } catch (error) {

        showAlert(error.message, 'danger');
    }
});

// FILTER BY MINIMUM MARKS
$('thresholdForm').addEventListener('submit', event => {

    event.preventDefault();

    const value = $('minMarks').value;
    const min = Number(value);

    if (
        value === '' ||
        !Number.isInteger(min) ||
        min < 0 ||
        min > 100
    ) {
        showAlert(
            'Enter a whole number between 0 and 100.',
            'danger'
        );
        return;
    }

    loadView({
        url: `${API}/reports/threshold?minMarks=${min}`,
        title: `Marks ${min} and Above`
    });
});

// SEARCH SUBJECT
$('subjectForm').addEventListener('submit', event => {

    event.preventDefault();

    const subject = $('reportSubject').value;

    if (!ALLOWED_SUBJECTS.includes(subject)) {
        showAlert('Please select a valid subject.', 'danger');
        return;
    }

    loadView({
        url: `${API}/reports/subject?subject=${encodeURIComponent(subject)}`,
        title: `Subject: ${subject}`
    });
});

// TOP SCORERS
$('topForm').addEventListener('submit', event => {

    event.preventDefault();

    const value = $('limit').value;
    const limit = Number(value);

    if (
        value === '' ||
        !Number.isInteger(limit) ||
        limit < 1 ||
        limit > 100
    ) {
        showAlert(
            'Enter a whole number between 1 and 100.',
            'danger'
        );
        return;
    }

    loadView({
        url: `${API}/reports/top?limit=${limit}`,
        title: `Top ${limit} Scorers`
    });
});

// ADD BUTTON
$('addBtn').addEventListener('click', () => {
    openModal();
});

// SHOW ALL RECORDS
$('showAllBtn').addEventListener('click', () => {

    $('thresholdForm').reset();
    $('subjectForm').reset();
    $('topForm').reset();

    loadView({
        url: API,
        title: 'All Student Records'
    });
});

// INITIAL PAGE LOAD
loadView(currentView);
