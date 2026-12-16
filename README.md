<div align="center">
  <img src="docs/images/Blueshield Logo.png" alt="BlueShield Logo" width="200"/>
  
  # BlueShield - Filtro de Luz Azul
  
  <p>Aplicativo Android moderno e eficiente para filtrar luz azul, desenvolvido do zero para resolver problemas de persistência em dispositivos com MIUI e garantir experiência fluida sem anúncios.</p>
  
  ![Android](https://img.shields.io/badge/Android-6.0%2B-green?logo=android)
  ![Kotlin](https://img.shields.io/badge/Kotlin-100%25-purple?logo=kotlin)
  ![License](https://img.shields.io/badge/License-MIT-blue)
  ![Offline](https://img.shields.io/badge/Offline-100%25-orange)
  ![No Ads](https://img.shields.io/badge/Ads-0-red)
  
  <img src="docs/images/Nuvem feliz.png" alt="Mascote BlueShield" width="150"/>
</div>

## 📸 Screenshots

<div align="center">
  <img src="docs/images/screenshot_menu_filtro.webp" alt="Menu Filtro" width="250"/>
  <img src="docs/images/screenshot_filtro_ativo.webp" alt="Filtro Ativo" width="250"/>
  <img src="docs/images/screenshot_menu_agendamento.webp" alt="Menu Agendamento" width="250"/>
</div>

<div align="center">
  <img src="docs/images/screenshot_menu_dicas_de_saude.webp" alt="Dicas de Saúde" width="250"/>
  <img src="docs/images/screenshot_menu_config.webp" alt="Configurações" width="250"/>
  <img src="docs/images/screenshot_menu_filtro_part2.webp" alt="Menu Filtro Parte 2" width="250"/>
</div>

## 🎯 Características Principais

- **100% Offline**: Funciona completamente sem conexão à internet
- **Sem Anúncios**: Zero publicidade, 100% focado em proteger seus olhos
- **Persistência Confiável**: Funciona perfeitamente no Redmi Note 10 e outros dispositivos MIUI
- **Interface Moderna**: Design inspirado no Duolingo com Material Design 3
- **Presets Inteligentes**: 5 modos predefinidos baseados em temperatura de cor (Kelvin)
- **Controle Preciso**: Ajuste temperatura, intensidade e atenuação (dimming) separadamente
- **Agendamento Automático**: Ritmo circadiano e agendamento manual personalizado
- **Fail-safe por Hardware**: Chacoalhe o dispositivo para desativar o filtro em emergências
- **Presets Personalizados**: Salve suas configurações favoritas

## 🌐 Offline First

O BlueShield é totalmente offline:
- Não requer conexão à internet para funcionar
- Nenhum dado é coletado ou enviado para servidores externos
- Todas as preferências são armazenadas localmente com DataStore
- Zero dependências de APIs ou serviços online
- Privacidade total garantida

## 🔧 Arquitetura Técnica

### Solução para o Problema de Persistência

O aplicativo original usava **Serviço de Acessibilidade**, que a MIUI mata constantemente. O BlueShield usa uma arquitetura híbrida moderna:

1. **AccessibilityService + Foreground Service**
   - Usa `TYPE_ACCESSIBILITY_OVERLAY` no Android 12+ para evitar bloqueio de toques
   - Foreground Service com notificação persistente garante alta prioridade
   - `START_STICKY` garante reinício automático se morto pelo sistema

2. **WindowManager Overlay de Duas Camadas**
   - Camada 1: Filtro de luz azul (temperatura de cor em Kelvin)
   - Camada 2: Atenuação (dimming) para reduzir brilho geral
   - Overlay não intercepta toques (`FLAG_NOT_TOUCHABLE`)

3. **WorkManager** para monitoramento
   - Verifica periodicamente se o filtro deve estar ativo
   - Reinicia automaticamente se necessário

4. **AlarmManager** para agendamento
   - Alarmes exatos para ativar/desativar em horários específicos
   - Suporte a ritmo circadiano (baseado no pôr do sol)

5. **BroadcastReceiver** para boot
   - Inicia automaticamente ao ligar o dispositivo (se configurado)

### Stack Tecnológico

- **Kotlin** - Linguagem moderna do Android
- **Jetpack Compose** - UI declarativa e reativa
- **Material Design 3** - Design system adaptado ao tema noturno
- **DataStore** - Persistência local de preferências (offline)
- **Coroutines & Flow** - Programação assíncrona e reativa
- **ViewModel** - Gerenciamento de estado
- **WorkManager** - Tarefas em background
- **AccessibilityService** - Overlay privilegiado no Android 12+
- **SensorManager** - Detecção de chacoalhada para fail-safe

## 📱 Funcionalidades

### Tela Principal
- **Toggle do Filtro**: Liga/desliga o filtro de luz azul
- **5 Presets Predefinidos**: Configurações otimizadas para diferentes momentos do dia
- **Presets Personalizados**: Salve suas configurações favoritas com nome personalizado
- **Controles de Ajuste Fino**:
  - Temperatura de cor (1000K-5000K): Quanto mais baixo, mais âmbar
  - Atenuação/Dimming (0-100%): Reduz o brilho geral da tela

### Tela de Agendamento
- **Ritmo Circadiano**: Ativa automaticamente baseado no pôr do sol local
- **Agendamento Manual**: Configure horários específicos para ligar e desligar
- **TimePicker Customizado**: Interface intuitiva para selecionar horários

### Tela de Dicas de Saúde
- **Regra 20-20-20**: Descanso periódico para os olhos
- **Luz Azul e Melatonina**: Entenda os efeitos no sono
- **Distância Ideal**: Recomendações ergonômicas
- **Iluminação Ambiente**: Melhores práticas
- **Lembrete de Piscar**: Evite olhos secos
- **Rotina de Sono**: Dicas para melhor descanso

### Recursos Avançados
- **Fail-safe por Hardware**: Chacoalhe o dispositivo com firmeza para desativar o filtro em emergências
- **Notificação Persistente**: Controle rápido do filtro na barra de notificações
- **Mascotes Animados**: Feedback visual amigável em cada tela

## 📱 Presets Disponíveis

| Preset | Temperatura | Atenuação | Badge | Uso Recomendado |
|--------|------------|-----------|-------|-----------------|
| **Modo Lua** | 3400K | 20% | - | Equilibrado para noite |
| **Modo Vela** | 2200K | 30% | - | Relaxamento total |
| **Pôr do Sol** | 2800K | 25% | - | Fim de tarde |
| **Lâmpada** | 4000K | 15% | - | Trabalho noturno |
| **Leitura Profunda** | 1200K | 40% | Anti-Insônia | Antes de dormir |

## 🚀 Como Compilar

### Requisitos

- Android Studio Iguana ou superior
- JDK 17 ou superior
- Android SDK 34
- Gradle 8.2+

### Passos

1. **Abrir o projeto no Android Studio**
   ```
   File → Open → Selecione a pasta BlueShield
   ```

2. **Aguardar sincronização do Gradle**
   - O Android Studio baixará automaticamente todas as dependências

3. **Conectar dispositivo ou emulador**
   - Via USB com modo desenvolvedor ativo
   - Ou usar emulador Android

4. **Compilar e Instalar**
   - Clique no botão ▶️ (Run) ou
   - Execute: `./gradlew installDebug` (Linux/Mac) ou `gradlew.bat installDebug` (Windows)

5. **Gerar APK de Release**
   ```bash
   ./gradlew assembleRelease
   ```
   APK estará em: `app/build/outputs/apk/release/`

## 🔐 Permissões

O aplicativo requer **1 permissão especial** em tempo de execução:

- **Serviço de Acessibilidade**: Para criar overlay que funciona no Android 12+ sem bloqueio de toques
  - O app NÃO monitora nem registra nenhum evento de acessibilidade
  - Usado apenas para o tipo de overlay privilegiado (`TYPE_ACCESSIBILITY_OVERLAY`)
  - Privacidade total garantida

Permissões automáticas (não requerem aprovação do usuário):
- `SYSTEM_ALERT_WINDOW`: Overlay sobre outras aplicações
- `FOREGROUND_SERVICE`: Para manter o filtro ativo em alta prioridade
- `FOREGROUND_SERVICE_SPECIAL_USE`: Tipo especial de foreground service para filtro
- `RECEIVE_BOOT_COMPLETED`: Para iniciar ao ligar o dispositivo
- `WAKE_LOCK`: Para garantir que o serviço não seja morto
- `POST_NOTIFICATIONS`: Para notificação persistente do filtro
- `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`: Evita encerramento na MIUI
- `SCHEDULE_EXACT_ALARM`: Para agendamento preciso de ativação/desativação

## 📖 Instruções de Uso

### Primeira Vez

1. Instale o aplicativo
2. Abra o BlueShield
3. Toque no switch do filtro
4. **Conceda a permissão de Acessibilidade** quando solicitado:
   - Você será levado às Configurações de Acessibilidade
   - Encontre "BlueShield" na lista
   - Ative o serviço
   - O app NÃO monitora suas ações, usa apenas para overlay privilegiado
5. O filtro será ativado automaticamente

### Ajustando o Filtro

- **Escolha um preset**: Toque em um dos 5 modos predefinidos (uma por linha)
- **Salve um preset personalizado**: Ajuste os valores e toque em "+ Salvar atual"
- **Ajuste manual**: Use os sliders de Temperatura e Atenuação
- **Desativar temporariamente**: Desligue o switch principal
- **Emergência**: Chacoalhe o dispositivo com firmeza para desativar imediatamente

### Configurando Agendamento

1. Vá na aba **Agendamento** (segunda aba)
2. Escolha entre:
   - **Ritmo Circadiano**: Ativa automaticamente ao pôr do sol
   - **Agendamento Manual**: Configure horários específicos
3. Toque nos botões "Ligar" e "Desligar" para ajustar os horários

### Redmi Note 10 / MIUI

Para garantir funcionamento perfeito na MIUI:

1. **Configurações** → **Aplicativos** → **Gerenciar aplicativos**
2. Encontre **BlueShield**
3. **Economia de bateria** → Selecione **Sem restrições**
4. **Iniciar automaticamente** → Ative
5. **Configurações** → **Apps** → **Permissões** → **Iniciar automaticamente** → Ative BlueShield

Isso impede que a MIUI mate o processo em segundo plano.

## 🆚 Comparação com o Original

| Característica | Original | BlueShield |
|---------------|----------|------------|
| Anúncios | ✅ Sim | ❌ Não |
| Conexão à Internet | 🌐 Necessária (ads) | ⚡ 100% Offline |
| Permissão Acessibilidade | ✅ Requerida (mal usada) | ✅ Usada corretamente (só overlay) |
| Reativação diária | ✅ Necessária na MIUI | ❌ Desnecessária |
| Overlay persistente | ❌ Instável | ✅ Estável |
| Toques funcionam (Android 12+) | ❌ Bloqueados | ✅ Sempre funcionam |
| Interface moderna | ❌ Antiga | ✅ Material Design 3 |
| Presets inteligentes | ❌ Limitados | ✅ 5 fixos + personalizados ilimitados |
| Agendamento | ⚠️ Básico | ✅ Ritmo circadiano + manual |
| Fail-safe de emergência | ❌ Não tem | ✅ Chacoalhar para desativar |
| Dicas de saúde | ❌ Não tem | ✅ Tela dedicada |
| Mascotes | ❌ Não tem | ✅ Estados em cada tela |

## 🛠️ Estrutura do Projeto

```
BlueShield/
├── app/
│   ├── src/main/
│   │   ├── java/com/blueshield/filter/
│   │   │   ├── MainActivity.kt                     # Activity principal + navegação
│   │   │   ├── model/
│   │   │   │   ├── FilterConfig.kt                 # Modelo de configuração
│   │   │   │   └── FilterPreset.kt                 # Presets predefinidos
│   │   │   ├── data/
│   │   │   │   └── FilterPreferences.kt            # Repositório DataStore (offline)
│   │   │   ├── service/
│   │   │   │   ├── FilterService.kt                # AccessibilityService + Foreground
│   │   │   │   ├── FilterScheduleManager.kt        # Gerenciamento de alarmes
│   │   │   │   └── ScheduleAlarmReceiver.kt        # Receiver para alarmes
│   │   │   ├── receiver/
│   │   │   │   └── BootReceiver.kt                 # Iniciar ao boot
│   │   │   ├── worker/
│   │   │   │   └── FilterMonitorWorker.kt          # Monitoramento WorkManager
│   │   │   ├── view/
│   │   │   │   └── FilterView.kt                   # View customizada do overlay
│   │   │   └── ui/
│   │   │       ├── MainViewModel.kt                # ViewModel principal
│   │   │       ├── screen/
│   │   │       │   ├── SplashScreen.kt             # Tela splash com mascote
│   │   │       │   ├── MainScreen.kt               # Tela principal com filtro
│   │   │       │   ├── ScheduleScreen.kt           # Tela de agendamento
│   │   │       │   └── SleepTipsScreen.kt          # Tela de dicas de saúde
│   │   │       ├── components/
│   │   │       │   ├── BottomNavBar.kt             # Barra de navegação inferior
│   │   │       │   ├── CustomSlider.kt             # Slider customizado
│   │   │       │   └── CustomSwitch.kt             # Switch customizado
│   │   │       └── theme/
│   │   │           ├── Color.kt                    # Paleta de cores Material 3
│   │   │           ├── Theme.kt                    # Tema escuro
│   │   │           ├── Type.kt                     # Tipografia (DIN Round)
│   │   │           └── PresetConfig.kt             # Configurações visuais de presets
│   │   ├── res/
│   │   │   ├── values/
│   │   │   │   ├── colors.xml                      # Cores do sistema
│   │   │   │   ├── strings.xml                     # Textos do app
│   │   │   │   └── themes.xml                      # Temas
│   │   │   ├── xml/
│   │   │   │   └── accessibility_config.xml        # Config do AccessibilityService
│   │   │   ├── drawable/                           # 30+ ícones vetoriais
│   │   │   └── drawable-nodpi/                     # Mascotes em PNG
│   │   └── AndroidManifest.xml                     # Manifesto do app
│   ├── build.gradle.kts                            # Build config do módulo
│   └── proguard-rules.pro                          # Regras ProGuard
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties               # Wrapper do Gradle
├── build.gradle.kts                                # Build config raiz
├── settings.gradle.kts                             # Settings do projeto
├── gradle.properties                               # Propriedades do Gradle
├── DESIGN.md                                       # Sistema de design completo
├── ARCHITECTURE.md                                 # Documentação da arquitetura
└── README.md                                       # Este arquivo
```

## 🧪 Testar no Dispositivo

### Via Android Studio

1. Ative **Opções de Desenvolvedor** no dispositivo:
   - Configurações → Sobre o telefone
   - Toque 7x em "Número da versão"

2. Ative **Depuração USB**:
   - Configurações → Opções de desenvolvedor
   - Ative "Depuração USB"

3. Conecte o dispositivo via USB

4. Execute o app no Android Studio

### Via APK

1. Gere o APK: `./gradlew assembleRelease`
2. Transfira para o dispositivo
3. Ative "Instalar de fontes desconhecidas"
4. Instale o APK

## 🐛 Solução de Problemas

### O filtro não aparece

1. Verifique se o **Serviço de Acessibilidade** está ativo:
   - Configurações → Acessibilidade → BlueShield → Ative
2. Verifique se a permissão de overlay foi concedida:
   - Configurações → Aplicativos → BlueShield → Permissões
   - Conceda "Sobrepor outros aplicativos"

### Os toques não funcionam no Android 12+

- Isso acontece quando o serviço de acessibilidade não está ativo
- Vá em Configurações → Acessibilidade → BlueShield → Ative o serviço
- O app usa `TYPE_ACCESSIBILITY_OVERLAY` para evitar o bloqueio de toques

### O filtro desaparece após algum tempo (MIUI)

1. Configurações → Bateria → BlueShield → Selecione "Sem restrições"
2. Configurações → Apps → BlueShield → Iniciar automaticamente → Ative
3. Configurações → Apps → BlueShield → Economia de bateria → Sem restrições
4. Remova o app das listas de limpeza automática da MIUI

### A cor do filtro não está correta

1. Ajuste a temperatura (Kelvin): valores mais baixos = mais âmbar/vermelho
2. Ajuste a atenuação: reduz o brilho geral da tela
3. Use um dos 5 presets como ponto de partida
4. Salve sua configuração favorita como preset personalizado

### O agendamento não funciona

1. Verifique se "Sem restrições de bateria" está ativo
2. Android 12+: Configurações → Apps → Acesso especial → Alarmes e lembretes → BlueShield → Permitir
3. Verifique se os horários estão configurados corretamente

### Preciso desativar urgentemente (tela muito escura)

**Chacoalhe o dispositivo com firmeza** - o acelerômetro desativa o filtro imediatamente

## ⚙️ Requisitos do Sistema

- **Android 6.0 (API 23)** ou superior
- Permissão de Acessibilidade (para overlay privilegiado)
- ~15 MB de espaço de armazenamento
- Nenhuma conexão à internet necessária

## 🎨 Design

O BlueShield segue princípios de design modernos:
- **Paleta Dark**: Otimizada para uso noturno (#0F0D2B como base)
- **Tipografia**: DIN Round (700/800) para consistência
- **Componentes**: Material Design 3 adaptado ao tema escuro
- **Mascotes**: Estados visuais em cada tela (feliz, dormindo, inteligente)
- **Ícones**: 30+ ícones vetoriais customizados
- **Feedback Visual**: Badges, gradientes, e animações sutis

Consulte `DESIGN.md` para o sistema de design completo.

## 📝 Licença

Este projeto é distribuído sob a licença MIT. Veja o arquivo `LICENSE` para mais detalhes.

Desenvolvido como uma alternativa pessoal ao aplicativo original "Night Mode - Blue Light Filter".

## 🙏 Créditos

- **Design**: Inspirado no Duolingo UX Reference
- **Paleta de Cores**: Adaptada do Google Stitch
- **Arquitetura**: Solução própria para problemas de persistência na MIUI
- **Mascotes**: Nuvens customizadas em diferentes estados emocionais
- Desenvolvido para resolver problemas reais de usuários frustrados com anúncios e instabilidade

## 📧 Suporte

Para problemas ou dúvidas:
- Consulte a seção "Solução de Problemas" acima
- Veja `ARCHITECTURE.md` para detalhes técnicos
- Veja `DESIGN.md` para sistema de design
- O código possui comentários inline explicativos

## 🔮 Roadmap Futuro

Possíveis melhorias futuras:
- [ ] Widget para homescreen
- [ ] Shortcuts dinâmicos para presets
- [ ] Integração com modo "Não Perturbe"
- [ ] Estatísticas de uso do filtro
- [ ] Temas alternativos (light mode para o app)
- [ ] Suporte a tablets e telas dobráveis
- [ ] Backup e restauração de configurações

---

**Versão**: 1.0.0  
**Última atualização**: Dezembro 2026  
**Compatibilidade**: Android 6.0+ (API 23+)  
**Tamanho do APK**: ~8 MB  
**Offline**: ✅ 100% funcional sem internet
