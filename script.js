'use strict';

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
    throw new Error('Cannot divide by zero');
  }
  return a / b;
}

/* ---------- Operator dispatch ---------- */

const OPERATIONS = {
  '+': add,
  '-': subtract,
  '*': multiply,
  '/': divide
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
  shouldResetCurrent: false
};

const display = document.querySelector('.display');

function updateDisplay(value) {
  display.textContent = value;
}

function formatResult(value) {
  if (!Number.isFinite(value)) {
    return 'Error';
  }
  return String(Math.round(value * 1e10) / 1e10);
}

function resetCalculator() {
  state.current = '0';
  state.previous = null;
  state.operator = null;
  state.shouldResetCurrent = false;
  updateDisplay(state.current);
}

/* ---------- Input handlers ---------- */

function appendDigit(digit) {
  if (state.shouldResetCurrent) {
    state.current = '0';
    state.shouldResetCurrent = false;
  }
  state.current = state.current === '0' ? digit : state.current + digit;
  updateDisplay(state.current);
}

function appendDecimal() {
  if (state.shouldResetCurrent) {
    state.current = '0';
    state.shouldResetCurrent = false;
  }
  if (!state.current.includes('.')) {
    state.current += '.';
    updateDisplay(state.current);
  }
}

function chooseOperator(operator) {
  if (state.operator !== null && !state.shouldResetCurrent) {
    evaluate();
  }
  state.previous = state.current;
  state.operator = operator;
  state.shouldResetCurrent = true;
}

function evaluate() {
  if (state.operator === null || state.previous === null) {
    return;
  }

  const a = Number(state.previous);
  const b = Number(state.current);

  try {
    state.current = formatResult(operate(state.operator, a, b));
  } catch (error) {
    state.current = 'Error';
  }

  state.previous = null;
  state.operator = null;
  state.shouldResetCurrent = true;
  updateDisplay(state.current);
}

/* ---------- Wiring ---------- */

function handleButtonClick(event) {
  const button = event.currentTarget;
  const { action, value } = button.dataset;

  if (state.current === 'Error' && action !== 'clear') {
    return;
  }

  switch (action) {
    case 'digit':
      appendDigit(value);
      break;
    case 'decimal':
      appendDecimal();
      break;
    case 'operator':
      chooseOperator(value);
      break;
    case 'equals':
      evaluate();
      break;
    case 'clear':
      resetCalculator();
      break;
    default:
      break;
  }
}

document.querySelectorAll('.btn-basic').forEach((button) => {
  button.addEventListener('click', handleButtonClick);
});

updateDisplay(state.current);
