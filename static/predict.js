// ================================
// LifeLink Symptoms Prediction JS
// ================================

// Add symptom from quick buttons to textarea.
function add(symptom) {
    const textarea = document.getElementById("symptomText");
    const current = textarea.value.trim();

    if (current === "") {
        textarea.value = symptom;
        return;
    }

    if (!current.toLowerCase().includes(symptom.toLowerCase())) {
        textarea.value = `${current}, ${symptom}`;
    }
}

function buildPrecautions(text, isEmergency) {
    const value = (text || "").toLowerCase();
    const precautions = [];

    if (/(pregnan|matern|mother|labor|delivery|contraction|baby|bleeding)/.test(value)) {
        precautions.push("Keep the patient resting on the left side if comfortable.");
        precautions.push("Do not give any medicine unless a doctor has advised it.");
        precautions.push("If there is bleeding, severe pain, or reduced baby movement, treat it as urgent.");
        precautions.push("Keep the patient calm and arrange quick medical transport.");
        return precautions;
    }

    if (/(chest pain|heart attack|stroke|breathing|breath|asthma|oxygen|unconscious|seizure|bleeding|accident)/.test(value)) {
        precautions.push("Keep the patient calm and still while waiting for help.");
        precautions.push("Loosen tight clothing and keep the airway clear.");
        precautions.push("Do not give food, alcohol, or unprescribed medicine.");
        precautions.push("If the person becomes unconscious or stops breathing, call emergency services immediately.");
        return precautions;
    }

    if (/(fever|cold|cough|vomiting|diarrhea|headache)/.test(value)) {
        precautions.push("Give small sips of water or ORS if the patient is conscious.");
        precautions.push("Let the patient rest in a comfortable position.");
        precautions.push("Monitor symptoms and seek a doctor if the condition gets worse.");
        precautions.push("Keep the patient away from heat, heavy food, and exhaustion.");
        return precautions;
    }

    if (isEmergency) {
        precautions.push("Stay with the patient and keep them calm.");
        precautions.push("Do not delay ambulance support.");
        precautions.push("Avoid giving any unknown medicine.");
        precautions.push("Share the exact symptoms with the medical team.");
        return precautions;
    }

    precautions.push("Rest, hydrate, and monitor symptoms closely.");
    precautions.push("If symptoms persist or worsen, please contact a doctor.");
    precautions.push("Avoid self-medication unless prescribed.");
    precautions.push("Book an ambulance if the condition becomes severe.");
    return precautions;
}

function renderPrecautions(text, isEmergency) {
    const value = (text || "").toLowerCase();
    const isMaternity = /(pregnan|matern|mother|labor|delivery|contraction|baby|bleeding)/.test(value);
    const title = isMaternity ? "Maternity Help & Precautions" : "Precautions";
    const precautions = buildPrecautions(text, isEmergency);

    return `
        <div style="margin-top:12px;padding:12px 14px;background:#ffffff;border:1px solid #d9e6f8;border-radius:10px;">
            <h4 style="margin:0 0 8px;color:#103b90;">${title}</h4>
            <ul style="margin:0;padding-left:18px;color:#304158;line-height:1.55;">
                ${precautions.map((item) => `<li>${item}</li>`).join("")}
            </ul>
        </div>
    `;
}

// Basic front-end triage for demo use.
function analyzeSymptoms() {
    const text = document.getElementById("symptomText").value.toLowerCase().trim();
    const resultBox = document.getElementById("result");

    if (text === "") {
        alert("Please enter or select symptoms.");
        return;
    }

    const emergencySymptoms = [
        "chest pain",
        "breathing",
        "breath",
        "unconscious",
        "seizure",
        "heart attack",
        "stroke",
        "bleeding",
        "accident",
        "pregnan",
        "matern",
        "labor",
        "delivery"
    ];

    const isEmergency = emergencySymptoms.some((symptom) => text.includes(symptom));
    const isMaternity = /(pregnan|matern|mother|labor|delivery|contraction|baby|bleeding)/.test(text);

    resultBox.style.display = "block";

    if (isEmergency) {
        resultBox.innerHTML = `
            <h3 style="color:#dc3545;">${isMaternity ? "Maternity Emergency Detected" : "Emergency Detected"}</h3>
            <p>
                Your symptoms indicate a <strong>medical emergency</strong>.
                Immediate ambulance assistance is recommended.
            </p>
            <a href="/booking" class="book-ambulance-btn">Book Ambulance Now</a>
            ${renderPrecautions(text, true)}
        `;
        return;
    }

    resultBox.innerHTML = `
        <h3 style="color:#198754;">No Immediate Emergency</h3>
        <p>
            Your symptoms appear <strong>non-critical</strong> at the moment.
            Please consult a doctor if symptoms persist.
        </p>
        <a href="/booking" class="book-ambulance-btn">Book Ambulance (Optional)</a>
        ${renderPrecautions(text, false)}
    `;
}
