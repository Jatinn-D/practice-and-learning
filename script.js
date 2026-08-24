'use strict';

const displayEl = document.getElementById('display');
const historyEl = document.getElementById('history');

const state = {
  current: '0',
  previous: null,
  operator: null,
  overwrite: false
};

const OPERATIONS = {
  '+': (a, b) => a + b,
  '-': (a, b) => a - b,
  '*': (a, b) => a * b,
  '/': (a, b) => (b === 0 ? NaN : a / b),
  '^': (a, b) => Math.pow(a, b)
};

const OPERATOR_SYMBOLS = {
  '+': '+',
  '-': '\u2212',
  '*': '\u00D7',
  '/': '\u00F7',
  '^': '^'
};

function formatNumber(value) {
  if (!Number.isFinite(value)) {
    return 'Error';
  }
  return parseFloat(value.toPrecision(12)).toString();
}

function render() {
  displayEl.textContent = state.current;
  historyEl.textContent = state.previous === null
    ? ''
    : `${state.previous} ${OPERATOR_SYMBOLS[state.operator]}`;
}

function appendDigit(digit) {
  if (state.current === 'Error') {
    clearAll();
  }
  if (state.overwrite || state.current === '0') {
    state.current = digit;
    state.overwrite = false;
  } else {
    state.current += digit;
  }
  render();
}

function appendDecimal() {
  if (state.current === 'Error') {
    clearAll();
  }
  if (state.overwrite) {
    state.current = '0';
    state.overwrite = false;
  }
  if (!state.current.includes('.')) {
    state.current += '.';
  }
  render();
}

function squareRoot() {
  const value = parseFloat(state.current);

  // Reject anything Math.sqrt cannot map to a real number before calling it,
  // rather than relying on formatNumber to catch the resulting NaN.
  if (!Number.isFinite(value) || value < 0) {
    state.current = 'Error';
  } else {
    state.current = formatNumber(Math.sqrt(value));
  }

  state.overwrite = true;
  render();
}

function power() {
  chooseOperator('^');
}

function chooseOperator(operator) {
  if (state.current === 'Error') {
    return;
  }
  if (state.previous !== null && !state.overwrite) {
    equals();
    if (state.current === 'Error') {
      return;
    }
  }
  state.previous = state.current;
  state.operator = operator;
  state.overwrite = true;
  render();
}

function equals() {
  if (state.previous === null || state.operator === null) {
    return;
  }
  const a = parseFloat(state.previous);
  const b = parseFloat(state.current);
  const result = OPERATIONS[state.operator](a, b);

  state.current = formatNumber(result);
  state.previous = null;
  state.operator = null;
  state.overwrite = true;
  render();
}

function clearAll() {
  state.current = '0';
  state.previous = null;
  state.operator = null;
  state.overwrite = false;
  render();
}

const ACTIONS = {
  clear: clearAll,
  sqrt: squareRoot,
  power: power,
  decimal: appendDecimal,
  equals: equals
};

document.querySelector('.keypad').addEventListener('click', (event) => {
  const button = event.target.closest('button');
  if (!button) {
    return;
  }
  const { digit, operator, action } = button.dataset;

  if (digit !== undefined) {
    appendDigit(digit);
  } else if (operator !== undefined) {
    chooseOperator(operator);
  } else if (action !== undefined) {
    ACTIONS[action]();
  }
});

render();
