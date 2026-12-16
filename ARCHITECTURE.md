# BlueShield - Arquitetura e Implementação

## Visão Geral Técnica

Este documento detalha as decisões técnicas e arquiteturais do aplicativo BlueShield, desenvolvido para resolver os problemas específicos do aplicativo original de filtro de luz azul.

## Problema Original Identificado

### Análise do APK Original

Através da análise do `night-mode-blue-light-filter-1-6-3.apk`, foram identificados:

1. **Dependências de Anúncios**:
   - Facebook Ads
   - Google AdMob
   - Bigo Ads
   - InMobi
   - MyTarget
   - Pangle (ByteDance)

2. **Bibliotecas Nativas**: 
   - `libblfhelper.so` - Helper nativo para o filtro
   - Múltiplas bibliotecas de tracking

3. **Problema de Permissão**:
   - O aplicativo provavelmente usa **Accessibility Service**
   - MIUI (Xiaomi) mata processos de acessibilidade agressivamente
   - Necessidade de reativação manual diária

## Solução Implementada

### 1. Arquitetura de Overlay Moderna

**Em vez de Accessibility Service:**

```kotlin
// FilterService.kt - Usando WindowManager Overlay
val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
} else {
    WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY
}
```

**Vantagens:**
- Permissão `SYSTEM_ALERT_WINDOW` é mais estável
- O sistema respeita mais esta permissão que acessibilidade
- Não é desativada automaticamente pela MIUI

### 2. Foreground Service com START_STICKY

```kotlin
override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    // ... lógica do serviço
    return START_STICKY  // Android reinicia se morto
}
```

**Estratégia de Sobrevivência:**
- Notificação persistente (required para foreground service)
- `START_STICKY` garante reinício pelo Android
- Prioridade IMPORTANCE_LOW para não incomodar

### 3. Triple Safety Net para MIUI

**Camada 1: Foreground Service**
- Serviço persistente com notificação

**Camada 2: WorkManager**
```kotlin
// FilterMonitorWorker.kt
class FilterMonitorWorker : CoroutineWorker {
    override suspend fun doWork(): Result {
        // Verifica se filtro deve estar ativo
        // Reinicia serviço se necessário
    }
}
```

**Camada 3: Boot Receiver**
```kotlin
// BootReceiver.kt
class BootReceiver : BroadcastReceiver {
    // Inicia filtro ao ligar dispositivo
}
```

## Stack Tecnológico Moderno

### Jetpack Compose

**Por que Compose?**
- UI declarativa e reativa
- Menos código boilerplate
- Performance superior
- Integração perfeita com ViewModel e Flow

**Exemplo da UI:**
```kotlin
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val config by viewModel.filterConfig.collectAsState()
    // UI atualiza automaticamente quando config muda
}
```

### DataStore (em vez de SharedPreferences)

**Vantagens:**
- API assíncrona com Coroutines
- Type-safe
- Flow-based para reatividade
- Suporte a migração

```kotlin
val filterConfigFlow: Flow<FilterConfig> = dataStore.data.map { 
    // Mapeia preferences para modelo
}
```

### Coroutines & Flow

**Programação Assíncrona Moderna:**
```kotlin
viewModelScope.launch {
    preferences.filterConfigFlow.collect { config ->
        // Reage a mudanças automaticamente
    }
}
```

## Cálculo de Cores (Temperatura Kelvin)

### Algoritmo de Conversão

```kotlin
fun calculateFilterColor(): Int {
    val alpha = (intensity * 2.55f).toInt()
    
    val (red, green, blue) = when {
        temperatureKelvin <= 1500 -> Triple(255, 50, 0)   // Vermelho profundo
        temperatureKelvin <= 2200 -> Triple(255, 100, 20)  // Âmbar
        temperatureKelvin <= 2800 -> Triple(255, 140, 50)  // Laranja
        temperatureKelvin <= 3400 -> Triple(255, 180, 90)  // Amarelo suave
        temperatureKelvin <= 4000 -> Triple(255, 210, 130) // Amarelo claro
        else -> Triple(255, 244, 229)                      // Branco quente
    }
    
    return Color.argb(alpha, red, green, blue)
}
```

**Baseado em:**
- Escala de temperatura de cor de Planck
- Adaptado para bloqueio efetivo de luz azul
- Valores calibrados para conforto visual

## Design System

### Paleta de Cores (Inspirada no Stitch)

```kotlin
// Design noturno para aplicativo de filtro de luz azul
val Surface = Color(0xFF0F0B3C)              // Azul noturno profundo
val Primary = Color(0xFFFFC174)              // Âmbar quente
val Secondary = Color(0xFF4EDEA3)            // Verde menta
val Tertiary = Color(0xFFF5C80C)             // Dourado
```

**Princípios:**
- Paleta escura para não forçar os olhos
- Cores quentes que não emitem luz azul
- Alto contraste para legibilidade

### Tipografia

**Sistema Duolingo-inspired:**
- Pesos Bold/ExtraBold para legibilidade
- Sem fontes finas (invisíveis em telas escuras)
- Espaçamento generoso

## Performance e Otimização

### ProGuard Rules

```proguard
# Mantém classes essenciais
-keep class com.blueshield.filter.** { *; }
-keep class * extends android.app.Service
```

**Redução de Tamanho:**
- Remoção de código não usado
- Ofuscação para segurança
- Otimização de bytecode

### Gestão de Memória

**Overlay View:**
- Uma única view reutilizada
- Atualização de propriedades em vez de recriação
- Remoção adequada no onDestroy

```kotlin
private fun updateOverlay(config: FilterConfig) {
    overlayView?.let { view ->
        // Apenas atualiza propriedades
        view.setBackgroundColor(config.calculateFilterColor())
        view.alpha = 1f - config.calculateDimmingAlpha()
    }
}
```

## Fluxo de Dados

```
User Input (UI)
    ↓
ViewModel
    ↓
DataStore (Preferences)
    ↓
Flow Emission
    ↓
Service Update
    ↓
Overlay Refresh
```

**Reativo e Unidirecional:**
- Uma única fonte de verdade (DataStore)
- Fluxo de dados previsível
- Fácil debug e teste

## Testes Recomendados

### Testes Unitários

```kotlin
@Test
fun `calculateFilterColor returns correct color for temperature`() {
    val config = FilterConfig(temperatureKelvin = 2200, intensity = 80)
    val color = config.calculateFilterColor()
    // Assert red component is high, blue is low
}
```

### Testes de Integração

- Verificar persistência no DataStore
- Testar lifecycle do Service
- Validar atualização do overlay

### Testes no Dispositivo (Essenciais)

1. **Redmi Note 10 / MIUI**:
   - Testar com otimização de bateria ativa
   - Verificar sobrevivência após limpeza de RAM
   - Testar reinício após boot

2. **Android Stock**:
   - Verificar comportamento padrão
   - Testar Doze mode
   - App Standby Buckets

## Futuras Melhorias

### Possíveis Adições

1. **Agendamento Automático**:
   - Ativar filtro baseado em horário do pôr do sol
   - API de localização para cálculo preciso

2. **Perfis Múltiplos**:
   - Diferentes configurações para diferentes horários
   - Perfis de trabalho, leitura, sono

3. **Estatísticas**:
   - Tempo de uso do filtro
   - Horas de proteção ocular

4. **Widget**:
   - Toggle rápido na home screen
   - Visualização de status

### Melhorias de UX

1. **Onboarding**:
   - Tutorial interativo na primeira vez
   - Explicação dos presets

2. **Preview em Tempo Real**:
   - Mostrar prévia do filtro antes de aplicar
   - Comparação lado a lado

3. **Dicas Contextuais**:
   - Sugestões baseadas em hora do dia
   - Lembretes de descanso ocular

## Conclusão

O BlueShield resolve os problemas fundamentais do aplicativo original:

✅ **Sem anúncios** - Código limpo, sem SDKs de propaganda
✅ **Persistência confiável** - Arquitetura moderna anti-kill da MIUI  
✅ **UX moderna** - Jetpack Compose + Material Design 3  
✅ **Performance** - Código otimizado, overlay eficiente  
✅ **Manutenibilidade** - Arquitetura limpa, bem documentada  

A abordagem de usar **WindowManager Overlay** em vez de **Accessibility Service** é a solução definitiva para o problema de reativação diária, especialmente em dispositivos MIUI.
