"use strict";
(function () {
  const storageKey = "pessoas";

  // Elements
  const form = document.getElementById("personForm");
  const hiddenId = document.getElementById("personId");
  const nomeInput = document.getElementById("nome");
  const idadeInput = document.getElementById("idade");
  const emailInput = document.getElementById("email");
  const saveBtn = document.getElementById("saveBtn");
  const cancelEditBtn = document.getElementById("cancelEditBtn");
  const clearAllBtn = document.getElementById("clearAllBtn");
  const tbody = document.getElementById("peopleTbody");
  const formMessage = document.getElementById("formMessage");

  let editingId = null;

  function loadPeople() {
    try {
      const raw = localStorage.getItem(storageKey);
      if (!raw) return [];
      const parsed = JSON.parse(raw);
      if (!Array.isArray(parsed)) return [];
      return parsed.filter(Boolean);
    } catch (err) {
      console.error("Failed to parse storage", err);
      return [];
    }
  }

  function savePeople(list) {
    localStorage.setItem(storageKey, JSON.stringify(list));
  }

  function nextId(list) {
    if (!list.length) return 1;
    const max = list.reduce((m, p) => (p.id > m ? p.id : m), 0);
    return max + 1;
  }

  function setMessage(text, isError = false) {
    formMessage.textContent = text || "";
    formMessage.style.color = isError ? "var(--color-danger)" : "var(--color-subtle)";
  }

  function resetForm() {
    editingId = null;
    hiddenId.value = "";
    form.reset();
    saveBtn.textContent = "Cadastrar";
    cancelEditBtn.hidden = true;
    setMessage("");
  }

  function validateInputs() {
    const nome = (nomeInput.value || "").trim();
    const idade = Number.parseInt(idadeInput.value, 10);
    const email = (emailInput.value || "").trim();

    if (!nome) {
      setMessage("Nome é obrigatório.", true);
      nomeInput.focus();
      return null;
    }
    if (!Number.isFinite(idade) || idade < 0 || idade > 120) {
      setMessage("Idade deve ser um número entre 0 e 120.", true);
      idadeInput.focus();
      return null;
    }
    const emailPattern = /^(?:[a-zA-Z0-9_'^&\/+`{}~!-]+(?:\.[a-zA-Z0-9_'^&\/+`{}~!-]+)*)@(?:[a-zA-Z0-9-]+\.)+[a-zA-Z]{2,}$/;
    if (!emailPattern.test(email)) {
      setMessage("Informe um email válido.", true);
      emailInput.focus();
      return null;
    }

    return { nome, idade, email };
  }

  function renderList() {
    const list = loadPeople();
    tbody.innerHTML = "";

    if (!list.length) {
      const tr = document.createElement("tr");
      const td = document.createElement("td");
      td.colSpan = 5;
      td.textContent = "Nenhuma pessoa cadastrada.";
      td.className = "muted";
      tr.appendChild(td);
      tbody.appendChild(tr);
      return;
    }

    for (const pessoa of list) {
      const tr = document.createElement("tr");

      const tdId = document.createElement("td");
      tdId.textContent = String(pessoa.id);

      const tdNome = document.createElement("td");
      tdNome.textContent = pessoa.nome;

      const tdIdade = document.createElement("td");
      tdIdade.textContent = String(pessoa.idade);

      const tdEmail = document.createElement("td");
      tdEmail.textContent = pessoa.email;

      const tdActions = document.createElement("td");
      const actionsRow = document.createElement("div");
      actionsRow.className = "row gap-2";

      const editBtn = document.createElement("button");
      editBtn.className = "button secondary";
      editBtn.type = "button";
      editBtn.textContent = "Editar";
      editBtn.addEventListener("click", () => {
        beginEdit(pessoa.id);
      });

      const deleteBtn = document.createElement("button");
      deleteBtn.className = "button secondary";
      deleteBtn.type = "button";
      deleteBtn.textContent = "Excluir";
      deleteBtn.addEventListener("click", () => {
        removePessoa(pessoa.id);
      });

      actionsRow.appendChild(editBtn);
      actionsRow.appendChild(deleteBtn);
      tdActions.appendChild(actionsRow);

      tr.appendChild(tdId);
      tr.appendChild(tdNome);
      tr.appendChild(tdIdade);
      tr.appendChild(tdEmail);
      tr.appendChild(tdActions);

      tbody.appendChild(tr);
    }
  }

  function beginEdit(id) {
    const list = loadPeople();
    const pessoa = list.find((p) => p.id === id);
    if (!pessoa) return;

    editingId = id;
    hiddenId.value = String(id);
    nomeInput.value = pessoa.nome;
    idadeInput.value = String(pessoa.idade);
    emailInput.value = pessoa.email;
    saveBtn.textContent = "Salvar";
    cancelEditBtn.hidden = false;
    setMessage("Editando registro #" + id);
    nomeInput.focus();
  }

  function removePessoa(id) {
    const list = loadPeople();
    const pessoa = list.find((p) => p.id === id);
    if (!pessoa) return;

    const ok = window.confirm(`Excluir registro de ${pessoa.nome}?`);
    if (!ok) return;

    const next = list.filter((p) => p.id !== id);
    savePeople(next);
    if (editingId === id) {
      resetForm();
    }
    renderList();
    setMessage("Registro excluído.");
  }

  function upsertPessoa(data) {
    const list = loadPeople();
    if (editingId != null) {
      const idx = list.findIndex((p) => p.id === editingId);
      if (idx !== -1) {
        list[idx] = { id: editingId, nome: data.nome, idade: data.idade, email: data.email };
      }
      savePeople(list);
      renderList();
      setMessage("Registro atualizado.");
      resetForm();
      return;
    }

    const id = nextId(list);
    const pessoa = { id, nome: data.nome, idade: data.idade, email: data.email };
    list.push(pessoa);
    savePeople(list);
    renderList();
    setMessage("Pessoa cadastrada com sucesso!");
    form.reset();
    nomeInput.focus();
  }

  // Event wiring
  form.addEventListener("submit", (e) => {
    e.preventDefault();
    const data = validateInputs();
    if (!data) return;
    upsertPessoa(data);
  });

  cancelEditBtn.addEventListener("click", () => {
    resetForm();
  });

  clearAllBtn.addEventListener("click", () => {
    const hasData = loadPeople().length > 0;
    if (!hasData) return;
    const ok = window.confirm("Remover todos os registros?");
    if (!ok) return;
    savePeople([]);
    resetForm();
    renderList();
    setMessage("Todos os registros foram removidos.");
  });

  // Initial render
  renderList();
})();
