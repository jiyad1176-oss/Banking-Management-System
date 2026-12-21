// ---------- Data kept in memory ----------
let customers = [], accounts = [], branches = [];

// ---------- Helpers ----------
const money = v => '₹' + Number(v).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

function esc(s) {
  return String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

let toastTimer;
function toast(msg, good = true) {
  const t = document.getElementById('toast');
  t.textContent = msg;
  t.className = 'show ' + (good ? 'good' : 'bad');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => (t.className = ''), 3500);
}

// Talks to the Java server. With data => POST, without data => GET.
async function api(url, data) {
  try {
    const options = {};
    if (data) {
      options.method = 'POST';
      options.headers = { 'Content-Type': 'application/x-www-form-urlencoded' };
      options.body = new URLSearchParams(data);
    }
    const res = await fetch(url, options);
    return await res.json();
  } catch (e) {
    return { ok: false, error: 'Cannot reach the server. Is WebServer running?' };
  }
}

// For list endpoints: always returns an array
async function list(url) {
  const result = await api(url);
  if (Array.isArray(result)) return result;
  toast(result.error || 'Could not load data', false);
  return [];
}

function renderTable(id, rows, cols) {
  const el = document.getElementById(id);
  if (!rows.length) { el.innerHTML = '<p class="empty">No records found.</p>'; return; }
  let html = '<table><thead><tr>' + cols.map(c => `<th>${c[1]}</th>`).join('') + '</tr></thead><tbody>';
  for (const r of rows) {
    html += '<tr>' + cols.map(c => `<td>${esc(c[2] ? c[2](r[c[0]]) : r[c[0]])}</td>`).join('') + '</tr>';
  }
  el.innerHTML = html + '</tbody></table>';
}

function fillSelect(id, items, valueKey, labelFn) {
  const sel = document.getElementById(id);
  const old = sel.value;
  sel.innerHTML = items.map(i => `<option value="${esc(i[valueKey])}">${esc(labelFn(i))}</option>`).join('');
  if ([...sel.options].some(o => o.value === old)) sel.value = old;
}

// ---------- Load and show everything ----------
async function loadAll() {
  [customers, accounts, branches] = await Promise.all([
    list('/api/customers'), list('/api/accounts'), list('/api/branches')
  ]);

  // dashboard
  const total = accounts.reduce((sum, a) => sum + Number(a.balance), 0);
  document.getElementById('stats').innerHTML =
    `<div class="stat"><div class="value">${customers.length}</div><div class="name">Customers</div></div>
     <div class="stat"><div class="value">${accounts.length}</div><div class="name">Accounts</div></div>
     <div class="stat"><div class="value">${money(total)}</div><div class="name">Total balance</div></div>`;

  renderTable('accountsTable', accounts, [
    ['account_no', 'Account No'], ['customer', 'Customer'], ['branch', 'Branch'],
    ['account_type', 'Type'], ['balance', 'Balance', money]
  ]);
  renderTable('customersTable', customers, [
    ['customer_id', 'ID'], ['name', 'Name'], ['phone', 'Phone'], ['email', 'Email']
  ]);

  // dropdowns
  const accLabel = a => `${a.account_no} - ${a.customer} (${a.account_type})`;
  ['depAcc', 'wdAcc', 'trFrom', 'trTo', 'stmtAcc'].forEach(id => fillSelect(id, accounts, 'account_no', accLabel));
  fillSelect('openCustomer', customers, 'customer_id', c => `${c.customer_id} - ${c.name}`);
  fillSelect('openBranch', branches, 'branch_id', b => `${b.branch_id} - ${b.branch_name}, ${b.city}`);
}

async function loadInfo() {
  renderTable('branchTable', await list('/api/branches'), [
    ['branch_id', 'ID'], ['branch_name', 'Branch'], ['city', 'City'], ['ifsc_code', 'IFSC']
  ]);
  renderTable('employeeTable', await list('/api/employees'), [
    ['emp_id', 'ID'], ['name', 'Name'], ['role', 'Role'], ['branch_name', 'Branch']
  ]);
  renderTable('typeTable', await list('/api/account-types'), [
    ['type_name', 'Type'], ['interest_rate', 'Interest %'], ['min_balance', 'Min balance']
  ]);
}

// ---------- Run an action (POST) and show the result ----------
async function act(url, data, form) {
  const res = await api(url, data);
  if (res.ok) {
    toast(res.message);
    if (form) form.reset();
    await loadAll();
  } else {
    toast(res.error, false);
  }
}

// ---------- Tabs ----------
document.querySelectorAll('#nav button').forEach(btn => btn.addEventListener('click', () => {
  document.querySelectorAll('#nav button').forEach(b => b.classList.remove('active'));
  document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
  btn.classList.add('active');
  document.getElementById('tab-' + btn.dataset.tab).classList.add('active');
  if (btn.dataset.tab === 'info') loadInfo();
  else loadAll();
}));

// ---------- Forms ----------
const $ = id => document.getElementById(id);

$('customerForm').addEventListener('submit', e => {
  e.preventDefault();
  act('/api/customer', Object.fromEntries(new FormData(e.target)), e.target);
});

$('accountForm').addEventListener('submit', e => {
  e.preventDefault();
  act('/api/account', {
    customerId: $('openCustomer').value, branchId: $('openBranch').value,
    type: $('openType').value, opening: $('openAmount').value
  }, e.target);
});

$('depositForm').addEventListener('submit', e => {
  e.preventDefault();
  act('/api/deposit', { acc: $('depAcc').value, amount: $('depAmt').value }, e.target);
});

$('withdrawForm').addEventListener('submit', e => {
  e.preventDefault();
  act('/api/withdraw', { acc: $('wdAcc').value, amount: $('wdAmt').value }, e.target);
});

$('transferForm').addEventListener('submit', e => {
  e.preventDefault();
  act('/api/transfer', { from: $('trFrom').value, to: $('trTo').value, amount: $('trAmt').value }, e.target);
});

// ---------- Balance, interest, statement ----------
$('btnBalance').addEventListener('click', async () => {
  const res = await api('/api/balance?acc=' + $('stmtAcc').value);
  if (res.ok) $('stmtResult').textContent = 'Balance: ' + money(res.balance);
  else toast(res.error, false);
});

$('btnInterest').addEventListener('click', async () => {
  const years = $('years').value;
  const res = await api(`/api/interest?acc=${$('stmtAcc').value}&years=${years}`);
  if (res.ok) $('stmtResult').textContent = `Interest for ${years} year(s): ${money(res.interest)}`;
  else toast(res.error, false);
});

$('btnStatement').addEventListener('click', async () => {
  $('stmtResult').textContent = '';
  const rows = await list('/api/transactions?acc=' + $('stmtAcc').value);
  renderTable('txnTable', rows, [
    ['txn_id', 'Txn ID'], ['txn_type', 'Type'], ['amount', 'Amount', money],
    ['txn_date', 'Date', d => String(d).slice(0, 19)]
  ]);
});

// ---------- Start ----------
loadAll();