// Emulador Android Studio: use "10.0.2.2"
// Celular físico via Expo Go na mesma rede Wi-Fi: troque pelo IP local do seu PC (ex: "192.168.1.100")
export const HOST_IP = "10.0.2.2";

// Porta única via Spring Cloud API Gateway (:8080)
export const GATEWAY_API = `http://${HOST_IP}:8080/api`;
export const IDENTIDADE_API = GATEWAY_API;
export const NOTIF_API = GATEWAY_API;
