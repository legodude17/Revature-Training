const inputEl = document.getElementById("taskName");
const addTaskEl = document.getElementById("addTask");
const taskListEl = document.getElementById("taskList");
const messageEl = document.getElementById("message");

function createTask() {
    messageEl.classList.add("hidden");
    const name = inputEl.value;
    if (name.length > 25) {
        messageEl.classList.remove("hidden");
        messageEl.textContent =
            "Task name cannot be longer than 25 characters.";
        return;
    }

    const taskId = taskListEl.children.length;

    const taskEl = document.createElement("div");
    taskEl.classList.add("task", "unfinished");
    taskListEl.appendChild(taskEl);

    const nameEl = document.createElement("p");
    nameEl.classList.add("task-name");
    nameEl.textContent = name;
    taskEl.appendChild(nameEl);

    const doneEl = document.createElement("button");
    doneEl.textContent = "Done";
    doneEl.classList.add("done");
    taskEl.appendChild(doneEl);

    const deleteEl = document.createElement("button");
    deleteEl.textContent = "Delete";
    deleteEl.classList.add("remove");
    taskEl.appendChild(deleteEl);

    inputEl.value = "";
}

inputEl.addEventListener("keypress", (ev) => {
    if (ev.key === "Enter") {
        createTask();
    }
});

addTaskEl.addEventListener("click", (ev) => {
    createTask();
});

taskListEl.addEventListener("click", (ev) => {
    if (ev.target.tagName !== "BUTTON") return;

    const taskEl = ev.target.parentElement;
    console.log(taskEl, ev.target.className);
    if (ev.target.classList.contains("done")) {
        taskEl.classList.remove("unfinished");
        taskEl.classList.add("finished");
        ev.target.disabled = true;
    } else if (ev.target.classList.contains("remove")) {
        taskListEl.removeChild(taskEl);
    }
});
