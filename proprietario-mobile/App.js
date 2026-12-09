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
  const [email, setEmail] = useState("joao@multaja.com");
  const [senha, setSenha] = useState("123456");
  const [notificacoes, setNotificacoes] = useState([]);
  const [defesaMap, setDefesaMap] = useState({});
  const fmtData = (iso) => (iso ? new Date(iso).toLocaleString("pt-BR") : "-");

  async function api(url, opts = {}) {
    const headers = { "Content-Type": "application/json", ...(opts.headers || {}) };
    if (token) headers.Authorization = `Bearer ${token}`;
    const res = await fetch(url, { ...opts, headers });
    const data = res.status === 204 ? null : await res.json().catch(() => null);
    if (!res.ok) throw new Error(`HTTP ${res.status} — ${data?.erro || "Erro"}`);
    return data;
  }

  async function carregar(tok) {
    const list = await api(`${NOTIF_API}/proprietario/notificacoes`, {
      headers: { Authorization: `Bearer ${tok}` },
    });
    setNotificacoes(list);
  }

  async function login() {
    try {
      const data = await api(`${IDENTIDADE_API}/auth/login`, {
        method: "POST",
        body: JSON.stringify({ email, senha }),
      });
      if (data.usuario.perfil !== "PROPRIETARIO") {
        Alert.alert("Acesso bloqueado", "Administradores devem usar o app MultaJá Admin.");
        return;
      }
      setToken(data.token);
      setUsuario(data.usuario);
      await carregar(data.token);
    } catch (e) {
      Alert.alert("Erro", e.message);
    }
  }

  async function contestar(ocorrenciaId) {
    try {
      await api(`${NOTIF_API}/proprietario/notificacoes/${ocorrenciaId}/contestar`, {
        method: "POST",
        body: JSON.stringify({ justificativa: defesaMap[ocorrenciaId] || "" }),
      });
      Alert.alert("Enviado", "Contestação registrada com sucesso!");
      await carregar(token);
    } catch (e) {
      Alert.alert("Erro", e.message);
    }
  }

  async function excluirDefesa(contestacaoId) {
    try {
      await api(`${NOTIF_API}/proprietario/contestacoes/${contestacaoId}`, { method: "DELETE" });
      Alert.alert("Excluída", "A notificação retornou para PENDENTE.");
      await carregar(token);
    } catch (e) {
      Alert.alert("Erro", e.message);
    }
  }

  async function testarIsolamento() {
    const idOutro = usuario.email.includes("joao")
      ? "10000000-0000-0000-0000-000000000003"
      : "10000000-0000-0000-0000-000000000001";
    try {
      await api(`${NOTIF_API}/proprietario/notificacoes/${idOutro}`);
    } catch (e) {
      Alert.alert("Isolamento Validado!", e.message);
    }
  }

  if (!token) {
    return (
      <SafeAreaView style={s.container}>
        <StatusBar style="light" />
        <View style={s.card}>
          <Text style={s.title}>🏠 MultaJá — Morador Mobile</Text>
          <Text style={s.muted}>App independente exclusivo do Proprietário</Text>
          <TextInput style={s.input} value={email} onChangeText={setEmail} placeholder="E-mail" placeholderTextColor="#a7f3d0" autoCapitalize="none" />
          <TextInput style={s.input} value={senha} onChangeText={setSenha} placeholder="Senha" placeholderTextColor="#a7f3d0" secureTextEntry />
          <TouchableOpacity style={s.btn} onPress={login}><Text style={s.btnDark}>Entrar</Text></TouchableOpacity>
          <View style={s.row}>
            <TouchableOpacity style={s.btnSec} onPress={() => { setEmail("joao@multaja.com"); setSenha("123456"); }}>
              <Text style={s.btnLight}>João (Ap 101)</Text>
            </TouchableOpacity>
            <TouchableOpacity style={s.btnSec} onPress={() => { setEmail("maria@multaja.com"); setSenha("123456"); }}>
              <Text style={s.btnLight}>Maria (Ap 204)</Text>
            </TouchableOpacity>
          </View>
        </View>
      </SafeAreaView>
    );
  }

  return (
    <SafeAreaView style={s.container}>
      <StatusBar style="light" />
      <View style={s.header}>
        <View>
          <Text style={s.title}>🏠 {usuario.nome}</Text>
          <Text style={s.muted}>{(usuario.unidades || []).map((u) => u.label).join(", ")}</Text>
        </View>
        <TouchableOpacity style={s.btnDanger} onPress={() => { setToken(null); setUsuario(null); }}>
          <Text style={s.btnLight}>Sair</Text>
        </TouchableOpacity>
      </View>

      <ScrollView contentContainerStyle={{ padding: 14 }}>
        <TouchableOpacity style={s.btnWarn} onPress={testarIsolamento}>
          <Text style={s.btnDark}>🔒 Testar Isolamento (Acessar Outra Unidade)</Text>
        </TouchableOpacity>

        {notificacoes.map((o) => (
          <View key={o.id} style={s.card}>
            <Text style={s.cardTitle}>{o.unidadeLabel} — {o.tipoInfracaoDescricao}</Text>
            <Text style={s.muted}>Data: {fmtData(o.dataHora)} • Status: {o.status}</Text>
            <Text style={s.muted}>Prazo p/ contestar: até {o.prazoLimiteContestacao}</Text>
            <Text style={s.body}>{o.descricao}</Text>
            <Text style={s.muted}>{o.reincidenciaNumero}ª ocorrência • Valor: R$ {Number(o.valorAplicado).toFixed(2)}</Text>

            {o.podeContestar && (
              <View style={{ marginTop: 8 }}>
                <TextInput
                  style={s.input}
                  value={defesaMap[o.id] || ""}
                  onChangeText={(txt) => setDefesaMap({ ...defesaMap, [o.id]: txt })}
                  placeholder="Escreva sua contestação..."
                  placeholderTextColor="#a7f3d0"
                  multiline
                />
                <TouchableOpacity style={s.btn} onPress={() => contestar(o.id)}>
                  <Text style={s.btnDark}>Enviar Contestação</Text>
                </TouchableOpacity>
              </View>
            )}

            {o.contestacao && (
              <View style={s.box}>
                <Text style={s.cardTitle}>Contestação ({o.contestacao.status})</Text>
                <Text style={s.body}>{o.contestacao.justificativa}</Text>
                {o.contestacao.status === "AGUARDANDO_ANALISE" ? (
                  <TouchableOpacity style={s.btnDanger} onPress={() => excluirDefesa(o.contestacao.id)}>
                    <Text style={s.btnLight}>Excluir Contestação</Text>
                  </TouchableOpacity>
                ) : (
                  <Text style={s.muted}>Parecer Admin: {o.contestacao.parecerAdmin || "-"}</Text>
                )}
              </View>
            )}
          </View>
        ))}
      </ScrollView>
    </SafeAreaView>
  );
}

const s = StyleSheet.create({
  container: { flex: 1, backgroundColor: "#022c22", paddingTop: 28 },
  header: { flexDirection: "row", justifyContent: "space-between", alignItems: "center", padding: 14, backgroundColor: "#052e16" },
  card: { backgroundColor: "#064e3b", borderRadius: 12, padding: 14, marginBottom: 12 },
  box: { backgroundColor: "#022c22", borderRadius: 8, padding: 10, marginTop: 8 },
  title: { color: "#ecfdf5", fontSize: 18, fontWeight: "700" },
  cardTitle: { color: "#ecfdf5", fontSize: 15, fontWeight: "700", marginBottom: 4 },
  muted: { color: "#a7f3d0", fontSize: 12, marginBottom: 4 },
  body: { color: "#d1fae5", marginVertical: 4 },
  input: { backgroundColor: "#022c22", color: "#fff", borderRadius: 8, padding: 10, marginVertical: 6, borderWidth: 1, borderColor: "#065f46" },
  btn: { backgroundColor: "#10b981", padding: 12, borderRadius: 8, alignItems: "center", marginTop: 6 },
  btnSec: { backgroundColor: "#065f46", padding: 10, borderRadius: 8 },
  btnWarn: { backgroundColor: "#f59e0b", padding: 10, borderRadius: 8, alignItems: "center", marginBottom: 12 },
  btnDanger: { backgroundColor: "#ef4444", padding: 10, borderRadius: 8, alignItems: "center", marginTop: 6 },
  btnDark: { color: "#022c22", fontWeight: "700", fontSize: 13 },
  btnLight: { color: "#fff", fontWeight: "700", fontSize: 13 },
  row: { flexDirection: "row", gap: 8, marginTop: 8 },
});
