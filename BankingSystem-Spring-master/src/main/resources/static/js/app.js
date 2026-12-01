const API = '';
let currentAccount = null;

const $ = (selector) => document.querySelector(selector);
const $$ = (selector) => [...document.querySelectorAll(selector)];
const money = (value) => new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(Number(value ?? 0));

async function request(path, method = 'GET', body = undefined) {
  const options = { method, headers: {} };
  if (body !== undefined) {
    options.headers['Content-Type'] = 'application/json';
    options.body = JSON.stringify(body);
  }
  let response;
  try {
    response = await fetch(`${API}${path}`, options);
  } catch (error) {
    throw new Error('Could not reach the backend. Check that Spring Boot is running on localhost:8080.');
  }
  const raw = await response.text();
  let data = raw;
  if (raw) {
    try { data = JSON.parse(raw); } catch { /* Plain-text exception response or numeric response. */ }
  }
  if (!response.ok) {
    const message = typeof data === 'string' ? data : (data?.message || JSON.stringify(data));
    throw new Error(message || `Request failed (HTTP ${response.status}).`);
  }
  return data;
}

function showMessage(element, message, type = '') {
  element.textContent = message;
  element.className = `message ${type}`.trim();
}
function formObject(form) { return Object.fromEntries(new FormData(form).entries()); }
function accountPayload(extra = {}) { return { accountNumber: currentAccount.accountNumber, ...extra }; }
function showAuthTab(tab) {
  const login = tab === 'login';
  $('#loginForm').classList.toggle('hidden', !login);
  $('#registerForm').classList.toggle('hidden', login);
  $$('[data-auth-tab]').forEach(button => button.classList.toggle('active', button.dataset.authTab === tab));
  $('#authTitle').textContent = login ? 'Sign in to your account' : 'Open your account';
  $('#authSubtitle').textContent = login ? 'Enter your account details to continue.' : 'Create your account in a few steps.';
  showMessage($('#authMessage'), '');
}
function enterBank(account) {
  currentAccount = account;
  $('#authView').classList.add('hidden');
  $('#bankView').classList.remove('hidden');
  $('#accountNumberLabel').textContent = account.accountNumber;
  $('#cpfLabel').textContent = account.cpf || 'CPF not returned';
  updateBalance(account.balance);
  loadHistory().catch(error => showResultsError('Transaction history', error));
}
function updateBalance(value) { $('#balanceValue').textContent = money(value); }
function leaveBank() {
  currentAccount = null;
  $('#bankView').classList.add('hidden');
  $('#authView').classList.remove('hidden');
  $('#loginForm').reset();
  showAuthTab('login');
}

$$('[data-auth-tab]').forEach(button => button.addEventListener('click', () => showAuthTab(button.dataset.authTab)));
$('#loginForm').addEventListener('submit', async event => {
  event.preventDefault();
  const data = formObject(event.currentTarget);
  try {
    const account = await request('/accounts/login', 'POST', { accountNumber: Number(data.accountNumber), password: data.password });
    if (!account) throw new Error('Incorrect password. Please try again.');
    enterBank(account);
  } catch (error) { showMessage($('#authMessage'), error.message, 'error'); }
});
$('#registerForm').addEventListener('submit', async event => {
  event.preventDefault();
  const form = event.currentTarget;
  const data = formObject(form);
  try {
    const accountNumber = await request('/accounts/register', 'POST', { cpf: data.cpf, password: data.password });
    form.reset();
    showAuthTab('login');
    showMessage($('#authMessage'), `Account created successfully! Your account number is ${accountNumber}. You can now sign in.`, 'success');
  } catch (error) {
    showMessage($('#authMessage'), error.message, 'error');
  }
});
$('#logoutButton').addEventListener('click', leaveBank);

async function refreshBalance() {
  const balance = await request('/accounts/balance', 'POST', accountPayload());
  updateBalance(balance);
  currentAccount.balance = balance;
}
$('#refreshBalance').addEventListener('click', async () => {
  try { await refreshBalance(); } catch (error) { showResultsError('Balance', error); }
});

function extractTransactionId(result) {
  if (result !== null && typeof result === 'object') {
    return result.transactionId ?? result.id ?? JSON.stringify(result);
  }
  return result;
}

function operationForm(formId, endpoint, messageId, extraBuilder, successText) {
  const form = $(formId);
  if (!form) return;

  form.addEventListener('submit', async event => {
    event.preventDefault();

    const submittedForm = event.currentTarget;
    const values = formObject(submittedForm);
    const message = $(messageId);

    try {
      const result = await request(endpoint, 'PUT', extraBuilder(values));
      const transactionId = extractTransactionId(result);

      if (typeof submittedForm?.reset === 'function') {
        submittedForm.reset();
      }

      showMessage(message, `${successText} Transaction ID: ${transactionId}`, 'success');

      await refreshBalance();
      await loadHistory();
    } catch (error) {
      console.error(error);
      showMessage(message, error.message, 'error');
    }
  });
}

operationForm(
  '#depositForm',
  '/transactions/deposit',
  '#depositMessage',
  values => ({ ...accountPayload(), amount: Number(values.amount) }),
  'Deposit successful.'
);

operationForm(
  '#withdrawForm',
  '/transactions/withdraw',
  '#withdrawMessage',
  values => ({ ...accountPayload(), amount: Number(values.amount) }),
  'Withdrawal successful.'
);

operationForm(
  '#transferForm',
  '/transactions/transfer',
  '#transferMessage',
  values => ({
    senderAccount: currentAccount.accountNumber,
    recipientAccount: Number(values.recipientAccount),
    amount: Number(values.amount)
  }),
  'Transfer successful.'
);

function showResultsError(title, error) {
  $('#resultsTitle').textContent = title;
  $('#resultsCount').textContent = 'REQUEST FAILED';
  $('#resultsContent').innerHTML = '';
  const message = document.createElement('div');
  message.className = 'message error';
  message.textContent = error.message;
  $('#resultsContent').append(message);
}
function showJson(title, data) {
  $('#resultsTitle').textContent = title;
  $('#resultsCount').textContent = Array.isArray(data) ? `${data.length} RESULT(S)` : '1 RESULT';
  $('#resultsContent').innerHTML = '';
  const pre = document.createElement('pre');
  pre.className = 'json-response';
  pre.textContent = JSON.stringify(data, null, 2);
  $('#resultsContent').append(pre);
}
function showTransactions(title, transactions) {
  $('#resultsTitle').textContent = title;
  $('#resultsCount').textContent = `${transactions.length} TRANSACTION(S)`;
  $('#resultsContent').innerHTML = '';
  if (!transactions.length) {
    const empty = document.createElement('div'); empty.className = 'empty-state'; empty.textContent = 'No transactions found.'; $('#resultsContent').append(empty); return;
  }
  const table = document.createElement('table'); table.className = 'transaction-table';
  table.innerHTML = '<thead><tr><th>ID</th><th>TYPE</th><th>AMOUNT</th><th>SENDER</th><th>RECIPIENT</th><th>DATE</th><th>STATUS</th></tr></thead>';
  const tbody = document.createElement('tbody');
  transactions.forEach(tx => {
    const tr = document.createElement('tr');
    [tx.id, tx.type, money(tx.amount), tx.sender ?? '—', tx.recipient ?? '—', tx.dateTime ? new Date(tx.dateTime).toLocaleString('pt-BR') : '—', tx.status].forEach((value, index) => {
      const td = document.createElement('td'); td.textContent = value ?? '—';
      if (index === 6) td.className = 'status';
      tr.append(td);
    });
    tbody.append(tr);
  });
  table.append(tbody); $('#resultsContent').append(table);
}
async function loadHistory() {
  const transactions = await request('/transactions/find/history', 'POST', accountPayload());
  showTransactions('Transaction history', transactions);
}
$('#historyButton').addEventListener('click', async () => { try { await loadHistory(); } catch (error) { showResultsError('Transaction history', error); } });
$('#findForm').addEventListener('submit', async event => {
  event.preventDefault(); const values = formObject(event.currentTarget);
  try { const tx = await request('/transactions/find', 'POST', accountPayload({ transactionId: Number(values.transactionId) })); showJson('Transaction details', tx); }
  catch (error) { showResultsError('Find transaction', error); }
});
$('#dateForm').addEventListener('submit', async event => {
  event.preventDefault(); const values = formObject(event.currentTarget);
  try { const txs = await request('/transactions/find/date', 'POST', accountPayload({ date: values.date })); showTransactions(`Transactions on ${values.date}`, txs); }
  catch (error) { showResultsError('Transactions by date', error); }
});
$('#depositsButton').addEventListener('click', async () => {
  try { const txs = await request('/transactions/find/deposit', 'POST', accountPayload()); showTransactions('Deposit history', txs); }
  catch (error) { showResultsError('Deposit history', error); }
});
$('#withdrawalsButton').addEventListener('click', async () => {
  try { const txs = await request('/transactions/find/withdraws', 'POST', accountPayload()); showTransactions('Withdrawal history', txs); }
  catch (error) { showResultsError('Withdrawal history', error); }
});
$('#accountsByBalanceForm').addEventListener('submit', async event => {
  event.preventDefault(); const values = formObject(event.currentTarget);
  try {
    const accounts = await request(`/accounts?balance=${encodeURIComponent(values.balance)}`);
    showJson('Accounts matching balance', accounts);
    showMessage($('#accountsByBalanceMessage'), 'This endpoint uses a query parameter because the backend defines it with @RequestParam.', 'success');
  } catch (error) { showMessage($('#accountsByBalanceMessage'), error.message, 'error'); }
});
