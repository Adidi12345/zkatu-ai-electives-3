let allCourses = [];
let selectedCourses = [];
const selectedTags = new Set();

document.addEventListener("DOMContentLoaded", () => {
    loadAllCourses();
    setupTagButtons();
    setupForms();
});

async function loadAllCourses() {
    const res = await fetch("/api/electives");
    allCourses = await res.json();
    renderCourses(allCourses, false);
}

function setupTagButtons() {
    document.querySelectorAll(".tag-btn").forEach(btn => {
        btn.addEventListener("click", () => {
            const tag = btn.dataset.tag;
            if (selectedTags.has(tag)) {
                selectedTags.delete(tag);
                btn.classList.remove("active");
            } else {
                selectedTags.add(tag);
                btn.classList.add("active");
            }
        });
    });
}

function setupForms() {
    document.getElementById("aiRecommendForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const payload = {
            institute: document.getElementById("institute").value,
            careerGoal: document.getElementById("careerGoal").value,
            interests: Array.from(selectedTags)
        };

        const res = await fetch("/api/electives/recommend", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        const recommended = await res.json();
        document.getElementById("catalogTitle").textContent = "✨ ЖИ ұсынған жеке рейтинг";
        document.getElementById("catalogSubtitle").textContent = "Сіздің қызығушылықтарыңыз бен мақсатыңызға қарай сұрыпталған";
        renderCourses(recommended, true);
    });

    document.getElementById("resetBtn").addEventListener("click", () => {
        document.getElementById("catalogTitle").textContent = "Элективті пәндер каталогы";
        document.getElementById("catalogSubtitle").textContent = "БҚАТУ білім беру бағдарламаларына арналған таңдау компоненттері";
        renderCourses(allCourses, false);
    });

    document.getElementById("chatForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const input = document.getElementById("chatInput");
        const message = input.value.trim();
        if (!message) return;

        appendChatMessage(message, "user");
        input.value = "";

        const res = await fetch("/api/electives/chat", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ message })
        });
        const data = await res.json();
        appendChatMessage(data.reply, "ai");
    });

    document.getElementById("exportPlanBtn").addEventListener("click", () => {
        if (selectedCourses.length === 0) {
            alert("Алдымен кем дегенде бір элективті пәнді таңдаңыз!");
            return;
        }
        let text = "ЖӘҢГІР ХАН АТЫНДАҒЫ БАТЫС ҚАЗАҚСТАН АГРАРЛЫҚ-ТЕХНИКАЛЫҚ УНИВЕРСИТЕТІ\n";
        text += "Студенттің жеке оқу жоспары (Элективті пәндер тізімі)\n";
        text += "==============================================================\n\n";
        selectedCourses.forEach((c, i) => {
            text += `${i + 1}. [${c.code}] ${c.title} — ${c.credits} кредит (${c.semester})\n`;
        });
        const total = selectedCourses.reduce((sum, c) => sum + c.credits, 0);
        text += `\nЖалпы таңдалған кредит саны: ${total} кредит\n`;

        const blob = new Blob([text], { type: "text/plain;charset=utf-8" });
        const link = document.createElement("a");
        link.href = URL.createObjectURL(blob);
        link.download = "ZKATU_IUP_Electives.txt";
        link.click();
    });
}

function renderCourses(courses, isAiMode) {
    const grid = document.getElementById("coursesGrid");
    grid.innerHTML = "";

    courses.forEach(course => {
        const isSelected = selectedCourses.some(c => c.code === course.code);
        const card = document.createElement("div");
        card.className = "course-card";
        card.innerHTML = `
            <div>
                <div class="course-top">
                    <span class="course-code">${course.code} • ${course.semester}</span>
                    ${isAiMode ? `<span class="match-badge">Сәйкестік: ${course.matchScore}%</span>` : ""}
                </div>
                <h3>${course.title}</h3>
                <div class="course-inst">🏛 ${course.institute}</div>
                <p class="course-desc">${course.description}</p>
                ${isAiMode && course.aiReason ? `<div class="ai-reason-box">${course.aiReason}</div>` : ""}
            </div>
            <div class="course-footer">
                <span class="credits-pill">${course.credits} кредит • ${course.careerOutcome}</span>
                <button class="btn-add ${isSelected ? "added" : ""}" onclick="toggleCourse('${course.code}')">
                    ${isSelected ? "✓ Қосылды" : "+ Жоспарға қосу"}
                </button>
            </div>
        `;
        grid.appendChild(card);
    });
}

function toggleCourse(code) {
    const idx = selectedCourses.findIndex(c => c.code === code);
    if (idx > -1) {
        selectedCourses.splice(idx, 1);
    } else {
        const course = allCourses.find(c => c.code === code);
        const currentCredits = selectedCourses.reduce((sum, c) => sum + c.credits, 0);
        if (currentCredits + course.credits > 15) {
            alert("Бір оқу жылында элективті пәндер бойынша максимум 15 кредит таңдауға болады!");
            return;
        }
        selectedCourses.push(course);
    }
    updateSelectedUI();
    document.querySelectorAll(".course-card").forEach(card => {
        const codeText = card.querySelector(".course-code").textContent;
        const btn = card.querySelector(".btn-add");
        const cCode = codeText.split("•")[0].trim();
        const active = selectedCourses.some(c => c.code === cCode);
        btn.textContent = active ? "✓ Қосылды" : "+ Жоспарға қосу";
        btn.classList.toggle("added", active);
    });
}

function updateSelectedUI() {
    const list = document.getElementById("selectedList");
    const totalCredits = selectedCourses.reduce((sum, c) => sum + c.credits, 0);
    document.getElementById("selectedCredits").textContent = totalCredits;

    if (selectedCourses.length === 0) {
        list.innerHTML = `<li class="empty-msg">Әзірге бірде-бір пән таңдалмаған. Тізімнен «Жоспарға қосу» батырмасын басыңыз.</li>`;
        return;
    }

    list.innerHTML = selectedCourses.map(c => `
        <li>
            <span><strong>[${c.code}]</strong> ${c.title} (${c.credits} кредит)</span>
            <button class="btn-remove" onclick="toggleCourse('${c.code}')">Өшіру</button>
        </li>
    `).join("");
}

function appendChatMessage(text, sender) {
    const box = document.getElementById("chatBox");
    const div = document.createElement("div");
    div.className = `msg ${sender}`;
    div.textContent = text;
    box.appendChild(div);
    box.scrollTop = box.scrollHeight;
}
