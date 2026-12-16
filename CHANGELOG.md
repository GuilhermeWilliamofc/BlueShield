# CHANGELOG

## [1.0.0] - 2026-12-16

### Primeira Release

#### 🎉 Características Principais
- **100% Offline**: Funciona completamente sem conexão à internet
- **Sem Anúncios**: Zero publicidade
- **Persistência Confiável**: Arquitetura híbrida com AccessibilityService + Foreground Service
- **Interface Moderna**: Design inspirado no Duolingo com Material Design 3
- **5 Presets Inteligentes**: Modos predefinidos baseados em temperatura de cor (Kelvin)
- **Presets Personalizados**: Salve configurações favoritas ilimitadas
- **Controle Preciso**: Ajuste temperatura (1000K-5000K), intensidade e atenuação separadamente
- **Agendamento Automático**: Ritmo circadiano e agendamento manual
- **Fail-safe por Hardware**: Chacoalhe o dispositivo para desativar em emergências
- **Mascotes Animados**: Feedback visual amigável em cada tela

#### 🔧 Arquitetura
- AccessibilityService + Foreground Service para persistência em MIUI
- WindowManager Overlay de duas camadas (filtro + dimming)
- WorkManager para monitoramento periódico
- AlarmManager para agendamento preciso
- BroadcastReceiver para auto-iniciar no boot
- DataStore para persistência local offline

#### 📱 Funcionalidades
- Tela Principal: Toggle do filtro, presets e ajuste fino
- Tela de Agendamento: Ritmo circadiano e agendamento manual
- Tela de Dicas de Saúde: 6 dicas sobre saúde ocular e sono
- Tela de Configurações: Fail-safe por chacoalhada e auto-iniciar
- Notificação persistente com controles rápidos

#### 🎨 Design
- Paleta Dark otimizada para uso noturno (#0F0D2B)
- Tipografia DIN Round (700/800)
- 30+ ícones vetoriais customizados
- 4 mascotes em diferentes estados emocionais
- Badges, gradientes e animações sutis

#### 🔒 Privacidade
- Nenhum dado coletado ou enviado
- 100% offline e local
- Código aberto (MIT License)

#### 📋 Requisitos
- Android 6.0 (API 23) ou superior
- Permissão de Acessibilidade (para overlay privilegiado)
- ~15 MB de espaço

#### ✅ Testado em
- Redmi Note 10 (MIUI)
- Android 12+
- Vários dispositivos com Android 6.0+
