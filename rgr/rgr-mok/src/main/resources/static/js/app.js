const message = document.getElementById("message");
const refreshButton = document.getElementById("refresh");
const isAdmin = document.body.dataset.role.split(",").some(role => role.trim() === "ADMIN");
const data = {};

const resources = [
    {
        key: "olympics",
        fields: [
            { key: "name", label: "Назва", max: 100 },
            { key: "year", label: "Рік", number: true },
            { key: "host_city", label: "Місто проведення", max: 100 }
        ]
    },
    {
        key: "sports",
        fields: [
            { key: "name", label: "Назва", max: 100 },
            { key: "olympics_id", label: "Олімпіада", relation: "olympics", number: true }
        ]
    },
    {
        key: "athletes",
        fields: [
            { key: "full_name", label: "Ім’я та прізвище", max: 150 },
            { key: "country", label: "Країна", max: 100 },
            { key: "sport_id", label: "Вид спорту", relation: "sports", number: true }
        ]
    }
];

function element(tag, text, className) {
    const node = document.createElement(tag);
    if (text !== undefined) node.textContent = text;
    if (className) node.className = className;
    return node;
}

function notify(text, error = false) {
    message.className = error ? "error" : "";
    message.textContent = text;
}

async function api(resource, options = {}) {
    const response = await fetch("/api/" + resource, {
        ...options,
        headers: { Accept: "application/json", ...options.headers }
    });

    if (response.redirected) {
        window.location.assign("/login");
        throw new Error("Увійдіть у систему повторно.");
    }

    if (!response.ok) {
        const body = await response.json().catch(() => ({}));
        if (response.status === 400) {
            throw new Error("Перевірте обов’язкові поля, довжину тексту та числові значення.");
        }
        if (response.status === 403) {
            throw new Error("Недостатньо прав або сесію захисту завершено. Увійдіть повторно.");
        }
        throw new Error(body.error || "Не вдалося виконати операцію: " + response.status);
    }

    return response.status === 204 ? null : response.json();
}

async function change(resource, method, body) {
    const csrf = await api("csrf");
    return api(resource, {
        method,
        headers: {
            "Content-Type": "application/json",
            [csrf.headerName]: csrf.token
        },
        ...(body ? { body: JSON.stringify(body) } : {})
    });
}

function createEditor(resource) {
    const form = element("form", undefined, "editor");
    const title = element("strong", "Додати запис", "editor-title");
    form.append(title);

    for (const field of resource.fields) {
        const label = element("label", field.label);
        const input = element(field.relation ? "select" : "input");
        input.name = field.key;
        input.required = true;

        if (field.relation) {
            const placeholder = new Option("Оберіть зі списку", "", true, true);
            placeholder.disabled = true;
            input.append(placeholder);
            for (const item of data[field.relation]) {
                input.append(new Option(item.name + " (ID: " + item.id + ")", item.id));
            }
        } else {
            input.type = field.number ? "number" : "text";
            if (field.number) {
                input.min = "1";
                input.step = "1";
            } else {
                input.maxLength = field.max;
            }
        }

        label.append(input);
        form.append(label);
    }

    const submit = element("button", "Додати");
    submit.type = "submit";
    const cancel = element("button", "Скасувати", "secondary");
    cancel.type = "button";
    cancel.hidden = true;

    function reset() {
        form.reset();
        delete form.dataset.id;
        title.textContent = "Додати запис";
        submit.textContent = "Додати";
        cancel.hidden = true;
    }

    cancel.addEventListener("click", reset);
    form.append(submit, cancel);

    form.addEventListener("submit", async event => {
        event.preventDefault();
        if (!form.reportValidity()) return;

        const body = {};
        for (const field of resource.fields) {
            const value = form.elements.namedItem(field.key).value.trim();
            if (!value) {
                notify("Заповніть усі поля змістовними значеннями.", true);
                return;
            }
            body[field.key] = field.number ? Number(value) : value;
        }

        const id = form.dataset.id;
        submit.disabled = true;
        try {
            await change(resource.key + (id ? "/" + id : ""), id ? "PUT" : "POST", body);
            await loadData();
            notify(id ? "Зміни збережено." : "Запис додано.");
        } catch (error) {
            notify(error.message, true);
        } finally {
            submit.disabled = false;
        }
    });

    return {
        form,
        edit(item) {
            for (const field of resource.fields) {
                form.elements.namedItem(field.key).value = item[field.key];
            }
            form.dataset.id = item.id;
            title.textContent = "Редагування запису №" + item.id;
            submit.textContent = "Зберегти зміни";
            cancel.hidden = false;
            form.scrollIntoView({ block: "center" });
            form.elements.namedItem(resource.fields[0].key).focus();
        }
    };
}

function renderResource(resource) {
    const tbody = document.getElementById(resource.key);
    const section = tbody.closest("section");
    const heading = tbody.closest("table").tHead.rows[0];
    section.querySelector(".editor")?.remove();
    heading.querySelector(".actions-heading")?.remove();
    tbody.replaceChildren();

    let editor;
    if (isAdmin) {
        editor = createEditor(resource);
        section.insertBefore(editor.form, section.querySelector(".table-wrap"));
        heading.append(element("th", "Дії", "actions-heading"));
    }

    for (const item of data[resource.key]) {
        const row = element("tr");
        row.append(element("td", item.id));

        for (const field of resource.fields) {
            let value = item[field.key];
            if (field.relation) {
                value = data[field.relation].find(parent => parent.id === value)?.name ?? value;
            }
            row.append(element("td", value));
        }

        if (isAdmin) {
            const cell = element("td");
            const actions = element("div", undefined, "actions");
            const edit = element("button", "Редагувати", "secondary");
            const remove = element("button", "Видалити", "danger");
            edit.type = remove.type = "button";
            edit.addEventListener("click", () => editor.edit(item));
            remove.addEventListener("click", async () => {
                const name = item.name ?? item.full_name;
                if (!window.confirm("Видалити запис «" + name + "»?")) return;
                remove.disabled = true;
                try {
                    await change(resource.key + "/" + item.id, "DELETE");
                    await loadData();
                    notify("Запис видалено.");
                } catch (error) {
                    notify(error.message, true);
                } finally {
                    remove.disabled = false;
                }
            });
            actions.append(edit, remove);
            cell.append(actions);
            row.append(cell);
        }
        tbody.append(row);
    }

    if (data[resource.key].length === 0) {
        const cell = element("td", "Записів немає.");
        cell.colSpan = resource.fields.length + 1 + (isAdmin ? 1 : 0);
        const row = element("tr");
        row.append(cell);
        tbody.append(row);
    }
}

async function loadData() {
    refreshButton.disabled = true;
    notify("Завантаження...");
    try {
        const values = await Promise.all(resources.map(resource => api(resource.key)));
        resources.forEach((resource, index) => { data[resource.key] = values[index]; });
        resources.forEach(renderResource);
        notify("Дані завантажено.");
    } catch (error) {
        notify(error.message, true);
        throw error;
    } finally {
        refreshButton.disabled = false;
    }
}

refreshButton.addEventListener("click", () => { loadData().catch(() => {}); });
loadData().catch(() => {});
