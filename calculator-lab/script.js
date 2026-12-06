'use strict';

const displayEl = document.getElementById('display');
const historyEl = document.getElementById('history');

/* ---------- Core arithmetic ---------- */

function add(a, b) {
  return a + b;
}

function subtract(a, b) {
  return a - b;
}

function multiply(a, b) {
  return a * b;
}

function divide(a, b) {
  if (b === 0) {
    return NaN;
  }
  return a / b;
}

function power(a, b) {
  return Math.pow(a, b);
}

/* ---------- Operator dispatch ---------- */

const OPERATIONS = {
  '+': add,
  '-': subtract,
  '*': multiply,
  '/': divide,
  '^': power
};

const OPERATOR_SYMBOLS = {
  '+': '+',
  '-': '−',
  '*': '×',
  '/': '÷',
  '^': '^'
};

function operate(operator, a, b) {
  const operation = OPERATIONS[operator];
  if (!operation) {
    throw new Error(`Unknown operator: ${operator}`);
  }
  return operation(a, b);
}

/* ---------- Calculator state ---------- */

const state = {
  current: '0',
  previous: null,
  operator: null,
  overwrite: false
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

/* ---------- Input handlers ---------- */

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

function choosePower() {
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

  let result;
  try {
    result = operate(state.operator, a, b);
  } catch (error) {
    result = NaN;
  }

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

/* ---------- Wiring ---------- */

const ACTIONS = {
  clear: clearAll,
  sqrt: squareRoot,
  power: choosePower,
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
