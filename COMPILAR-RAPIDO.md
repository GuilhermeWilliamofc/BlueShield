# GUIA RÁPIDO - Compilar no Android Studio

## ⚡ Passos Rápidos (5 minutos)

### 1. Abrir Projeto
1. Abra o **Android Studio**
2. Clique em **"Open"**
3. Navegue até: `C:\Users\AMD\Documents\Python\Projetinhos\Android\Filtro Luz Azul\BlueShield`
4. Clique **OK**

### 2. Aguardar Sync do Gradle
- Aguarde a barra de progresso na parte inferior
- Pode demorar 2-3 minutos na primeira vez
- Quando aparecer "Gradle sync finished" ✅ está pronto

### 3. Compilar
- Clique no botão **Build** (martelo 🔨) no topo
- Ou: **Build → Build Bundle(s) / APK(s) → Build APK(s)**
- Aguarde 1-2 minutos

### 4. Localizar o APK
O APK estará em:
```
BlueShield\app\build\outputs\apk\debug\app-debug.apk
```

## 📱 Instalar no Celular

**Opção 1 - Via USB:**
1. Conecte o Redmi Note 10
2. Habilite depuração USB (já expliquei antes)
3. Arraste o APK para o celular
4. Instale

**Opção 2 - Direto do Android Studio:**
1. Conecte o celular
2. Selecione o dispositivo no topo
3. Clique no botão ▶️ verde **Run**
4. Pronto!

## ⚠️ Se der erro no Sync

Se aparecer erro de SDK ou versão:
1. **File → Settings**
2. **Appearance & Behavior → System Settings → Android SDK**
3. Marque **Android 14.0 (API 34)**
4. Clique **Apply** e aguarde download
5. Clique **OK**

Depois tente compilar novamente.

---

**É MUITO MAIS RÁPIDO no Android Studio que pela linha de comando!**
