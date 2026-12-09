import React, { useState } from "react";
import {
  SafeAreaView, ScrollView, View, Text, TextInput,
  TouchableOpacity, StyleSheet, Alert
} from "react-native";
import { StatusBar } from "expo-status-bar";
import { IDENTIDADE_API, NOTIF_API } from "./src/config";

export default function App() {
  const [token, setToken] = useState(null);
  const [usuario, setUsuario] = useState(null);
  const [email, setEmail] = useState("admin@multaja.com");
  const [senha, setSenha] = useState("admin123");
  const [aba, setAba] = useState("NOTIF");
  const [notificacoes, setNotificacoes] = useState([]);
  const [contestacoes, setContestacoes] = useState([]);
  const [unidades, setUnidades] = useState([]);
  const [tipos, setTipos] = useState([]);
  const [selUnidade, setSelUnidade] = useState(null);
  const [selTipo, setSelTipo] = useState(null);
  const [dataHora, setDataHora] = useState(() => new Date().toISOString().slice(0, 16));
  const [descricao, setDescricao] = useState("");
  const [parecerMap, setParecerMap] = useState({});

  const fmtData = (iso) => (iso ? new Date(iso).toLocaleString("pt-BR") : "-");

  async function api(url, opts = {}) {
    const headers = { "Content-Type": "application/json", ...(opts.headers || {}) };
    if (token) headers.Authorization = `Bearer ${token}`;
    const res = await fetch(url, { ...opts, headers });
    const data = res.status === 204 ? null : await res.json().catch(() => null);
    if (!res.ok) throw new Error(data?.erro || `HTTP ${res.status}`);
    return data;
  }

  async function carregarTudo(tok) {
    const h = { Authorization: `Bearer ${tok}` };
    const [u, t, n, c] = await Promise.all([
      api(`${IDENTIDADE_API}/unidades`, { headers: h }),
      api(`${NOTIF_API}/admin/tipos-infracao`, { headers: h }),
      api(`${NOTIF_API}/admin/notificacoes`, { headers: h }),
      api(`${NOTIF_API}/admin/contestacoes`, { headers: h }),
    ]);
    setUnidades(u);
    setTipos(t.filter((x) => x.ativo));
    setNotificacoes(n);
    setContestacoes(c);
    if (u.length && !selUnidade) setSelUnidade(u[0].id);
    if (t.length && !selTipo) setSelTipo(t[0].id);
  }

  async function login() {
    try {
      const data = await api(`${IDENTIDADE_API}/auth/login`, {
        method: "POST",
        body: JSON.stringify({ email, senha }),
      });
      if (data.usuario.perfil !== "ADMIN") {
        Alert.alert("Acesso bloqueado", "Este aplicativo é exclusivo para Administradores.");
        return;
      }
      setToken(data.token);
      setUsuario(data.usuario);
      await carregarTudo(data.token);
    } catch (e) {
      Alert.alert("Erro", e.message);
    }
  }

  async function criarNotificacao() {
    try {
      const criada = await api(`${NOTIF_API}/admin/notificacoes`, {
        method: "POST",
        body: JSON.stringify({
          unidadeId: selUnidade,
          tipoInfracaoId: selTipo,
          dataHora: dataHora ? (dataHora.length === 16 ? dataHora + ":00" : dataHora) : null,
          descricao,
        }),
      });
      setDescricao("");
      Alert.alert("Sucesso", `Registrada (${criada.reincidenciaNumero}ª ocorr. — R$ ${Number(criada.valorAplicado).toFixed(2)})`);
      await carregarTudo(token);
      setAba("NOTIF");
    } catch (e) {
      Alert.alert("Erro", e.message);
    }
  }

  async function julgar(id, decisao) {
    try {
      await api(`${NOTIF_API}/admin/contestacoes/${id}/analisar`, {
        method: "PATCH",
        body: JSON.stringify({ decisao, justificativa: parecerMap[id] || "" }),
      });
      Alert.alert("Julgado", `Contestação marcada como ${decisao}.`);
      await carregarTudo(token);
    } catch (e) {
      Alert.alert("Erro", e.message);
    }
  }

  if (!token) {
    return (
      <SafeAreaView style={s.container}>
        <StatusBar style="light" />
        <View style={s.card}>
          <Text style={s.title}>🏢 MultaJá — Admin Mobile</Text>
          <Text style={s.muted}>Acesso exclusivo do Administrador (perfil ADMIN)</Text>
          <TextInput style={s.input} value={email} onChangeText={setEmail} placeholder="E-mail" placeholderTextColor="#94a3b8" autoCapitalize="none" />
          <TextInput style={s.input} value={senha} onChangeText={setSenha} placeholder="Senha" placeholderTextColor="#94a3b8" secureTextEntry />
          <TouchableOpacity style={s.btn} onPress={login}><Text style={s.btnTxt}>Entrar como Admin</Text></TouchableOpacity>
        </View>
      </SafeAreaView>
    );
  }

  return (
    <SafeAreaView style={s.container}>
      <StatusBar style="light" />
      <View style={s.header}>
        <View>
          <Text style={s.title}>🏢 MultaJá Admin</Text>
          <Text style={s.muted}>{usuario.nome}</Text>
        </View>
        <TouchableOpacity style={s.btnDanger} onPress={() => { setToken(null); setUsuario(null); }}>
          <Text style={s.btnTxt}>Sair</Text>
        </TouchableOpacity>
      </View>

      <View style={s.tabs}>
        <TouchableOpacity style={[s.tab, aba === "NOTIF" && s.tabAtv]} onPress={() => setAba("NOTIF")}><Text style={s.btnTxt}>Notificações</Text></TouchableOpacity>
        <TouchableOpacity style={[s.tab, aba === "NOVA" && s.tabAtv]} onPress={() => setAba("NOVA")}><Text style={s.btnTxt}>+ Nova</Text></TouchableOpacity>
        <TouchableOpacity style={[s.tab, aba === "CONT" && s.tabAtv]} onPress={() => setAba("CONT")}><Text style={s.btnTxt}>Contestações</Text></TouchableOpacity>
      </View>

      <ScrollView contentContainerStyle={{ padding: 14 }}>
        {aba === "NOTIF" && notificacoes.map((o) => (
          <View key={o.id} style={s.card}>
            <Text style={s.cardTitle}>{o.unidadeLabel} • {o.tipoInfracaoDescricao}</Text>
            <Text style={s.muted}>{o.proprietarioNome} | Data: {fmtData(o.dataHora)} | Status: {o.status}</Text>
            <Text style={s.body}>{o.descricao}</Text>
            <Text style={s.muted}>{o.reincidenciaNumero}ª ocorrência • Valor: R$ {Number(o.valorAplicado).toFixed(2)}</Text>
            {o.contestacao && (
              <Text style={s.muted}>
                Contestação ({o.contestacao.status} em {fmtData(o.contestacao.dataSubmissao)}): {o.contestacao.justificativa}
              </Text>
            )}
          </View>
        ))}

        {aba === "NOVA" && (
          <View style={s.card}>
            <Text style={s.cardTitle}>Nova Notificação</Text>
            <Text style={s.muted}>Unidade:</Text>
            <View style={s.row}>
              {unidades.map((u) => (
                <TouchableOpacity key={u.id} style={[s.chip, selUnidade === u.id && s.chipAtv]} onPress={() => setSelUnidade(u.id)}>
                  <Text style={s.btnTxt}>{u.label}</Text>
                </TouchableOpacity>
              ))}
            </View>
            <Text style={s.muted}>Tipo de Infração:</Text>
            <View style={s.row}>
              {tipos.map((t) => (
                <TouchableOpacity key={t.id} style={[s.chip, selTipo === t.id && s.chipAtv]} onPress={() => setSelTipo(t.id)}>
                  <Text style={s.btnTxt}>{t.descricao}</Text>
                </TouchableOpacity>
              ))}
            </View>
            <Text style={s.muted}>Data/Hora da Ocorrência (AAAA-MM-DDTHH:MM):</Text>
            <TextInput style={s.input} value={dataHora} onChangeText={setDataHora} placeholder="2026-12-09T18:00" placeholderTextColor="#94a3b8" />
            <TextInput style={s.input} value={descricao} onChangeText={setDescricao} placeholder="Descrição da ocorrência..." placeholderTextColor="#94a3b8" multiline />
            <TouchableOpacity style={s.btn} onPress={criarNotificacao}><Text style={s.btnTxt}>Registrar Notificação</Text></TouchableOpacity>
          </View>
        )}

        {aba === "CONT" && contestacoes.map((c) => (
          <View key={c.id} style={s.card}>
            <Text style={s.cardTitle}>{c.unidadeLabel} — {c.tipoInfracao}</Text>
            <Text style={s.muted}>Status: {c.status}</Text>
            <Text style={s.body}>Defesa: {c.justificativa}</Text>
            {c.status === "AGUARDANDO_ANALISE" ? (
              <>
                <TextInput
                  style={s.input}
                  value={parecerMap[c.id] || ""}
                  onChangeText={(txt) => setParecerMap({ ...parecerMap, [c.id]: txt })}
                  placeholder="Parecer / justificativa (obrigatório ao rejeitar)"
                  placeholderTextColor="#94a3b8"
                />
                <View style={s.row}>
                  <TouchableOpacity style={s.btnOk} onPress={() => julgar(c.id, "ACEITA")}><Text style={s.btnTxt}>Aceitar</Text></TouchableOpacity>
                  <TouchableOpacity style={s.btnDanger} onPress={() => julgar(c.id, "REJEITADA")}><Text style={s.btnTxt}>Rejeitar</Text></TouchableOpacity>
                </View>
              </>
            ) : (
              <Text style={s.muted}>Parecer: {c.parecerAdmin || "-"}</Text>
            )}
          </View>
        ))}
      </ScrollView>
    </SafeAreaView>
  );
}

const s = StyleSheet.create({
  container: { flex: 1, backgroundColor: "#0f172a", paddingTop: 28 },
  header: { flexDirection: "row", justifyContent: "space-between", alignItems: "center", padding: 14, backgroundColor: "#0b1220" },
  tabs: { flexDirection: "row", gap: 8, paddingHorizontal: 14, paddingTop: 10 },
  tab: { backgroundColor: "#1e293b", paddingVertical: 8, paddingHorizontal: 12, borderRadius: 8 },
  tabAtv: { backgroundColor: "#3b82f6" },
  card: { backgroundColor: "#1e293b", borderRadius: 12, padding: 14, marginBottom: 12 },
  title: { color: "#f8fafc", fontSize: 18, fontWeight: "700" },
  cardTitle: { color: "#f8fafc", fontSize: 15, fontWeight: "700", marginBottom: 4 },
  muted: { color: "#94a3b8", fontSize: 12, marginBottom: 6 },
  body: { color: "#e2e8f0", marginVertical: 6 },
  input: { backgroundColor: "#0f172a", color: "#fff", borderRadius: 8, padding: 10, marginVertical: 6, borderWidth: 1, borderColor: "#334155" },
  btn: { backgroundColor: "#3b82f6", padding: 12, borderRadius: 8, alignItems: "center", marginTop: 6 },
  btnOk: { backgroundColor: "#16a34a", padding: 10, borderRadius: 8 },
  btnDanger: { backgroundColor: "#ef4444", padding: 10, borderRadius: 8 },
  btnTxt: { color: "#fff", fontWeight: "700", fontSize: 13 },
  row: { flexDirection: "row", flexWrap: "wrap", gap: 8, marginVertical: 6 },
  chip: { backgroundColor: "#334155", padding: 8, borderRadius: 8 },
  chipAtv: { backgroundColor: "#2563eb" },
});
