"use strict";
(function(){
  const $ = (id) => document.getElementById(id);
  const nome = $("nome");
  const idade = $("idade");
  const email = $("email");
  const btn = $("btnCadastrar");
  const msg = $("msg");
  const lista = $("lista");

  function setMsg(text, ok){
    msg.style.display = text ? "inline-flex" : "none";
    msg.textContent = text || "";
    msg.style.color = ok ? "var(--color-positive)" : "var(--color-text)";
  }

  async function fetchPessoas(){
    try{
      const res = await fetch('/api/pessoas');
      if(!res.ok) throw new Error('Falha ao buscar');
      const data = await res.json();
      renderLista(data);
    }catch(e){ setMsg('Erro ao listar', false); }
  }

  function renderLista(pessoas){
    lista.innerHTML = '';
    if(!pessoas.length){
      lista.innerHTML = '<div class="muted">Nenhuma pessoa cadastrada.</div>';
      return;
    }
    for(const p of pessoas){
      const row = document.createElement('div');
      row.className = 'glass rounded border p-2';
      row.textContent = `#${p.id} — ${p.nome} (${p.idade}) • ${p.email}`;
      lista.appendChild(row);
    }
  }

  async function cadastrar(){
    const payload = {
      nome: nome.value.trim(),
      idade: Number(idade.value),
      email: email.value.trim()
    };
    if(!payload.nome || !payload.email || !payload.idade){
      setMsg('Preencha todos os campos.', false);
      return;
    }
    btn.disabled = true;
    setMsg('Enviando...', true);
    try{
      const res = await fetch('/api/pessoas', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      const data = await res.json();
      if(!res.ok){ throw new Error(data.error || 'Erro ao cadastrar'); }
      setMsg('Cadastro realizado!', true);
      nome.value = '';
      idade.value = '';
      email.value = '';
      await fetchPessoas();
    }catch(e){
      setMsg(e.message, false);
    }finally{
      btn.disabled = false;
    }
  }

  btn?.addEventListener('click', cadastrar);
  window.addEventListener('DOMContentLoaded', fetchPessoas);
})();
