// Retira tudo que não for dígito
function d(v) { return v.replace(/\D/g, ''); }

export function mascararCPF(v) {
  v = d(v).slice(0, 11);
  if (v.length > 9) return v.replace(/(\d{3})(\d{3})(\d{3})(\d{0,2})/, '$1.$2.$3-$4');
  if (v.length > 6) return v.replace(/(\d{3})(\d{3})(\d{0,3})/,        '$1.$2.$3');
  if (v.length > 3) return v.replace(/(\d{3})(\d{0,3})/,               '$1.$2');
  return v;
}

export function mascararCNPJ(v) {
  v = d(v).slice(0, 14);
  if (v.length > 12) return v.replace(/(\d{2})(\d{3})(\d{3})(\d{4})(\d{0,2})/, '$1.$2.$3/$4-$5');
  if (v.length > 8)  return v.replace(/(\d{2})(\d{3})(\d{3})(\d{0,4})/,        '$1.$2.$3/$4');
  if (v.length > 5)  return v.replace(/(\d{2})(\d{3})(\d{0,3})/,               '$1.$2.$3');
  if (v.length > 2)  return v.replace(/(\d{2})(\d{0,3})/,                       '$1.$2');
  return v;
}

// Celular: (00) 00000-0000   /   Fixo: (00) 0000-0000
export function mascararCelular(v) {
  v = d(v).slice(0, 11);
  if (v.length > 7)  return v.replace(/(\d{2})(\d{5})(\d{0,4})/, '($1) $2-$3');
  if (v.length > 2)  return v.replace(/(\d{2})(\d{0,5})/,        '($1) $2');
  return v;
}

export function mascararFixo(v) {
  v = d(v).slice(0, 10);
  if (v.length > 6)  return v.replace(/(\d{2})(\d{4})(\d{0,4})/, '($1) $2-$3');
  if (v.length > 2)  return v.replace(/(\d{2})(\d{0,4})/,        '($1) $2');
  return v;
}

// CEP: 00000-000
export function mascararCEP(v) {
  v = d(v).slice(0, 8);
  if (v.length > 5) return v.replace(/(\d{5})(\d{0,3})/, '$1-$2');
  return v;
}

// Data: 00/00/0000
export function mascararData(v) {
  v = d(v).slice(0, 8);
  if (v.length > 4) return v.replace(/(\d{2})(\d{2})(\d{0,4})/, '$1/$2/$3');
  if (v.length > 2) return v.replace(/(\d{2})(\d{0,2})/,        '$1/$2');
  return v;
}

// Aplica CPF ou CNPJ automaticamente pelo tipo
export function mascararDocumento(v, tipo) {
  return tipo === 'Pessoa Jurídica' ? mascararCNPJ(v) : mascararCPF(v);
}
