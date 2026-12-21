const form = document.querySelector('#booking');
const status = document.querySelector('#status');
const schedule = document.querySelector('#schedule');

async function refresh() {
  const response = await fetch('/api/bookings');
  if (!response.ok) throw new Error('Schedule could not load.');
  const bookings = await response.json();
  schedule.replaceChildren();
  for (const booking of bookings) {
    const row = document.createElement('li');
    row.textContent = booking.slot.replace('T', ' ').slice(0, 16) + ' · ' + booking.purpose;
    schedule.append(row);
  }
}

form.addEventListener('submit', async event => {
  event.preventDefault();
  const button = form.querySelector('button');
  button.disabled = true;
  try {
    const response = await fetch('/api/bookings', {
      method: 'POST',
      headers: {'Content-Type': 'application/json'},
      body: JSON.stringify(Object.fromEntries(new FormData(form)))
    });
    if (response.status === 409) {
      status.textContent = 'This slot is already booked. Choose another hour.';
      return;
    }
    if (!response.ok) {
      status.textContent = 'Use a whole-hour start time and enter an activity.';
      return;
    }
    form.reset();
    status.textContent = 'Slot reserved.';
    try { await refresh(); }
    catch { status.textContent = 'Slot reserved. Reload to refresh the schedule.'; }
  } catch {
    status.textContent = 'Could not confirm the booking. Reload the schedule before retrying.';
  } finally {
    button.disabled = false;
  }
});
refresh().catch(error => { status.textContent = error.message; });
