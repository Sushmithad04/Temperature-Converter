/**
 * ThermoConvert - Modern Temperature Platform Logic Engine
 */

document.addEventListener('DOMContentLoaded', () => {
  // DOM Elements
  const tempInput = document.getElementById('temp-input');
  const sourceUnit = document.getElementById('source-unit');
  const targetUnit = document.getElementById('target-unit');
  const swapBtn = document.getElementById('swap-btn');
  
  const resultValue = document.getElementById('result-value');
  const resultUnitSymbol = document.getElementById('result-unit-symbol');
  const formulaView = document.getElementById('formula-view');
  const errorMsg = document.getElementById('error-msg');

  // Matrix Elements
  const matrixC = document.getElementById('matrix-c');
  const matrixF = document.getElementById('matrix-f');
  const matrixK = document.getElementById('matrix-k');
  const matrixR = document.getElementById('matrix-r');

  // Thermometer Elements
  const thermoLiquid = document.getElementById('thermo-liquid');
  const thermoBulb = document.getElementById('thermo-bulb');
  const thermalBadge = document.getElementById('thermal-badge');
  const thermalDesc = document.getElementById('thermal-desc');

  // Batch Elements
  const batchInput = document.getElementById('batch-input');
  const batchConvertBtn = document.getElementById('batch-convert-btn');
  const batchTableBody = document.getElementById('batch-table-body');

  // History Elements
  const historyTableBody = document.getElementById('history-table-body');
  const clearHistoryBtn = document.getElementById('clear-history-btn');
  const exportCsvBtn = document.getElementById('export-csv-btn');

  // State
  let history = JSON.parse(localStorage.getItem('thermo_history') || '[]');

  // Absolute Zero Boundaries
  const ABSOLUTE_ZERO = {
    CELSIUS: -273.15,
    FAHRENHEIT: -459.67,
    KELVIN: 0,
    RANKINE: 0
  };

  const SYMBOLS = {
    CELSIUS: '°C',
    FAHRENHEIT: '°F',
    KELVIN: 'K',
    RANKINE: '°R'
  };

  // --- Core Conversion Math ---
  function toCelsius(val, unit) {
    switch (unit) {
      case 'CELSIUS': return val;
      case 'FAHRENHEIT': return (val - 32) * 5 / 9;
      case 'KELVIN': return val - 273.15;
      case 'RANKINE': return (val - 491.67) * 5 / 9;
      default: return val;
    }
  }

  function fromCelsius(celsiusVal, target) {
    switch (target) {
      case 'CELSIUS': return celsiusVal;
      case 'FAHRENHEIT': return (celsiusVal * 9 / 5) + 32;
      case 'KELVIN': return celsiusVal + 273.15;
      case 'RANKINE': return (celsiusVal + 273.15) * 9 / 5;
      default: return celsiusVal;
    }
  }

  function getFormulaText(src, tgt) {
    if (src === tgt) return 'Identical units (no conversion needed)';
    if (src === 'CELSIUS' && tgt === 'FAHRENHEIT') return '°F = (°C × 9/5) + 32';
    if (src === 'FAHRENHEIT' && tgt === 'CELSIUS') return '°C = (°F - 32) × 5/9';
    if (src === 'CELSIUS' && tgt === 'KELVIN') return 'K = °C + 273.15';
    if (src === 'KELVIN' && tgt === 'CELSIUS') return '°C = K - 273.15';
    if (src === 'FAHRENHEIT' && tgt === 'KELVIN') return 'K = ((°F - 32) × 5/9) + 273.15';
    if (src === 'KELVIN' && tgt === 'FAHRENHEIT') return '°F = ((K - 273.15) × 9/5) + 32';
    return `Converted via baseline: ${src} → Celsius → ${tgt}`;
  }

  // --- Main Calculation Handler ---
  function calculate() {
    const rawVal = tempInput.value.trim();
    errorMsg.classList.remove('visible');
    errorMsg.textContent = '';

    if (rawVal === '') {
      resultValue.textContent = '--';
      return;
    }

    const inputVal = parseFloat(rawVal);
    if (isNaN(inputVal)) {
      resultValue.textContent = '--';
      showError('Please enter a valid numeric value.');
      return;
    }

    const src = sourceUnit.value;
    const tgt = targetUnit.value;

    // Check Absolute Zero boundary
    if (inputVal < ABSOLUTE_ZERO[src]) {
      resultValue.textContent = '--';
      showError(`Invalid Input: ${inputVal} ${SYMBOLS[src]} is below Absolute Zero (${ABSOLUTE_ZERO[src]} ${SYMBOLS[src]}).`);
      return;
    }

    const celsiusVal = toCelsius(inputVal, src);
    const convertedResult = fromCelsius(celsiusVal, tgt);

    // Update Result Hero
    resultValue.textContent = convertedResult.toFixed(2);
    resultUnitSymbol.textContent = SYMBOLS[tgt];
    formulaView.textContent = `Formula: ${getFormulaText(src, tgt)}`;

    // Update Multi-Unit Grid Matrix
    const valC = fromCelsius(celsiusVal, 'CELSIUS');
    const valF = fromCelsius(celsiusVal, 'FAHRENHEIT');
    const valK = fromCelsius(celsiusVal, 'KELVIN');
    const valR = fromCelsius(celsiusVal, 'RANKINE');

    matrixC.textContent = `${valC.toFixed(2)} °C`;
    matrixF.textContent = `${valF.toFixed(2)} °F`;
    matrixK.textContent = `${valK.toFixed(2)} K`;
    matrixR.textContent = `${valR.toFixed(2)} °R`;

    // Update Visual Thermometer Gauge
    updateThermometer(celsiusVal);

    // Record History item (debounced)
    addHistoryRecord(inputVal, src, convertedResult, tgt, getFormulaText(src, tgt));
  }

  function showError(msg) {
    errorMsg.textContent = msg;
    errorMsg.classList.add('visible');
  }

  // --- Thermometer Visualizer ---
  function updateThermometer(celsius) {
    // Map -30°C to 110°C range to 0% - 100% height
    const minScale = -30;
    const maxScale = 110;
    let percent = ((celsius - minScale) / (maxScale - minScale)) * 100;
    percent = Math.max(5, Math.min(100, percent));

    thermoLiquid.style.height = `${percent}%`;

    // Dynamic gradient color and state badge
    if (celsius < -100) {
      setGaugeColor('#38bdf8', '#1d4ed8'); // Deep Ice Blue
      setThermalState('Cryogenic Zone', 'Extreme sub-zero temperatures. Liquids freeze solid.');
    } else if (celsius < 0) {
      setGaugeColor('#38bdf8', '#3b82f6'); // Cold Blue
      setThermalState('Freezing Cold', 'Water freezes to ice at or below this point.');
    } else if (celsius <= 15) {
      setGaugeColor('#34d399', '#059669'); // Chilly Green
      setThermalState('Chilly / Cool', 'Crisp outdoor weather or refrigerator temperature.');
    } else if (celsius <= 25) {
      setGaugeColor('#10b981', '#047857'); // Comfortable Emerald
      setThermalState('Room Temperature', 'Ideal comfortable indoor climate (20°C - 25°C).');
    } else if (celsius <= 38) {
      setGaugeColor('#f59e0b', '#d97706'); // Warm Amber
      setThermalState('Human Body Temp', 'Normal human body core temperature is around 37°C.');
    } else if (celsius < 100) {
      setGaugeColor('#f97316', '#c2410c'); // Hot Orange
      setThermalState('Scalding Hot', 'Hot water temperature capable of causing burns.');
    } else {
      setGaugeColor('#f43f5e', '#b91c1c'); // Boiling Red
      setThermalState('Boiling Point', 'Water boils to steam under standard atmosphere (100°C).');
    }
  }

  function setGaugeColor(c1, c2) {
    thermoLiquid.style.background = `linear-gradient(to top, ${c2}, ${c1})`;
    thermoBulb.style.background = `linear-gradient(135deg, ${c2}, ${c1})`;
    thermoBulb.style.boxShadow = `0 0 20px ${c1}88`;
    thermalBadge.style.color = c1;
    thermalBadge.style.borderColor = `${c1}55`;
    thermalBadge.style.backgroundColor = `${c1}15`;
  }

  function setThermalState(title, desc) {
    thermalBadge.textContent = title;
    thermalDesc.textContent = desc;
  }

  // --- History Management ---
  let debounceTimer;
  function addHistoryRecord(val, src, result, tgt, formula) {
    clearTimeout(debounceTimer);
    debounceTimer = setTimeout(() => {
      const now = new Date();
      const timeStr = now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });

      // Avoid duplicate consecutive entries
      if (history.length > 0) {
        const last = history[0];
        if (last.val === val && last.src === src && last.tgt === tgt) return;
      }

      history.unshift({
        time: timeStr,
        val: val.toFixed(2),
        src: SYMBOLS[src],
        result: result.toFixed(2),
        tgt: SYMBOLS[tgt],
        formula: formula
      });

      if (history.length > 30) history.pop();

      localStorage.setItem('thermo_history', JSON.stringify(history));
      renderHistoryTable();
    }, 800);
  }

  function renderHistoryTable() {
    historyTableBody.innerHTML = '';
    if (history.length === 0) {
      historyTableBody.innerHTML = `<tr><td colspan="4" style="text-align: center; color: var(--text-dim);">No history recorded yet.</td></tr>`;
      return;
    }

    history.forEach(item => {
      const row = document.createElement('tr');
      row.innerHTML = `
        <td style="color: var(--text-muted); font-size: 0.8rem;">${item.time}</td>
        <td><strong>${item.val} ${item.src}</strong></td>
        <td style="color: var(--accent-cyan); font-weight: 700;">${item.result} ${item.tgt}</td>
        <td style="font-style: italic; color: var(--text-muted); font-size: 0.85rem;">${item.formula}</td>
      `;
      historyTableBody.appendChild(row);
    });
  }

  // Export CSV
  exportCsvBtn.addEventListener('click', () => {
    if (history.length === 0) {
      alert('No history records available to export.');
      return;
    }

    let csvContent = "data:text/csv;charset=utf-8,Time,Input Value,Source Unit,Result Value,Target Unit,Formula\n";
    history.forEach(r => {
      csvContent += `"${r.time}","${r.val}","${r.src}","${r.result}","${r.tgt}","${r.formula}"\n`;
    });

    const encodedUri = encodeURI(csvContent);
    const link = document.createElement('a');
    link.setAttribute('href', encodedUri);
    link.setAttribute('download', `thermoconvert_history_${Date.now()}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  });

  clearHistoryBtn.addEventListener('click', () => {
    history = [];
    localStorage.removeItem('thermo_history');
    renderHistoryTable();
  });

  // --- Batch Conversion ---
  function computeBatch() {
    const raw = batchInput.value.trim();
    batchTableBody.innerHTML = '';

    if (!raw) return;

    const values = raw.split(',').map(s => parseFloat(s.trim())).filter(n => !isNaN(n));

    if (values.length === 0) {
      batchTableBody.innerHTML = `<tr><td colspan="4" style="text-align: center; color: var(--accent-rose);">No valid numbers found in input.</td></tr>`;
      return;
    }

    values.forEach(valC => {
      const f = fromCelsius(valC, 'FAHRENHEIT');
      const k = fromCelsius(valC, 'KELVIN');
      const r = fromCelsius(valC, 'RANKINE');

      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td><strong>${valC.toFixed(2)} °C</strong></td>
        <td style="color: var(--accent-cyan);">${f.toFixed(2)} °F</td>
        <td style="color: var(--accent-amber);">${k.toFixed(2)} K</td>
        <td style="color: var(--accent-purple);">${r.toFixed(2)} °R</td>
      `;
      batchTableBody.appendChild(tr);
    });
  }

  batchConvertBtn.addEventListener('click', computeBatch);

  // --- Preset Chips Event Handlers ---
  const presets = {
    'preset-freezing': { val: 0, unit: 'CELSIUS' },
    'preset-room': { val: 20, unit: 'CELSIUS' },
    'preset-body': { val: 37, unit: 'CELSIUS' },
    'preset-boiling': { val: 100, unit: 'CELSIUS' },
    'preset-abs-zero': { val: -273.15, unit: 'CELSIUS' },
    'preset-dry-ice': { val: -78.5, unit: 'CELSIUS' },
    'preset-sun': { val: 5505, unit: 'CELSIUS' }
  };

  Object.keys(presets).forEach(id => {
    const btn = document.getElementById(id);
    if (btn) {
      btn.addEventListener('click', () => {
        sourceUnit.value = presets[id].unit;
        tempInput.value = presets[id].val;
        calculate();
      });
    }
  });

  // Event Listeners for Live Inputs
  tempInput.addEventListener('input', calculate);
  sourceUnit.addEventListener('change', calculate);
  targetUnit.addEventListener('change', calculate);

  swapBtn.addEventListener('click', () => {
    const temp = sourceUnit.value;
    sourceUnit.value = targetUnit.value;
    targetUnit.value = temp;
    calculate();
  });

  // Initial Execution
  calculate();
  computeBatch();
  renderHistoryTable();
});
