# Instruções rápidas para agentes de código (Copilot / AI)

Resumo curto
- Projeto Android (Kotlin + Jetpack Compose). Código principal em `app/src/main/java/com/mercadoapp`.
- Entrypoints: `MercadoApp.kt` (Application) e `MainActivity.kt` (Compose UI).

Arquitetura e fluxo de dados (essencial)
- Camadas: domínio (`domain/model`, `domain/repository`), UI (`ui/theme`), e código de app em raiz `app`.
- Persistência: o projeto usa Room (dependências em `app/build.gradle.kts`) — procure implementações de DAO/Database se precisar persistir dados.
- Fluxo típico: UI -> ViewModel (compose + flows) -> `ShoppingRepository` (interface em `domain/repository/ShoppingRepository.kt`) -> camada de dados/Room. O `ShoppingRepository` expõe Flows para sessão, produtos e totais; preferir operações suspensas/Flows conforme a interface.

Pontos de integração externos
- CameraX e ML Kit (text recognition) estão incluídos nas dependências — código de captura/scan ficará acoplado à câmera e ao processamento ML (busque por usos de `com.google.mlkit` e `androidx.camera`).
- Geração de PDF usa `com.itextpdf:itext7-core` e compartilhamento usa `FileProvider` configurado em `AndroidManifest.xml` + `res/xml/file_paths.xml`.

Convensões do projeto (úteis para mudanças automáticas)
- Kotlin/JVM target = 17 (ver `kotlinOptions.jvmTarget` em `app/build.gradle.kts`).
- Min SDK = 24, Compile/Target SDK = 34. Use APIs compatíveis.
- UI em Compose: `MainActivity` usa `setContent { MercadoappTheme { ... } }`. Componentes recomponíveis ficam sob `ui`.
- Pacote base: `com.mercadoapp`. Respeite esse namespace ao gerar/alterar arquivos.

Comandos de desenvolvedor (Windows / PowerShell)
- Build debug (local):  .\\gradlew.bat assembleDebug
- Testes unitários JVM: .\\gradlew.bat testDebugUnitTest
- Instrumentação (device/emulador conectado): .\\gradlew.bat connectedAndroidTest  (requer emulador ou dispositivo físico)
- Limpando/forçando build: .\\gradlew.bat clean assembleDebug

Trechos e exemplos para referências rápidas
- Composable de entrada: `Greeting(name: String)` definido em `MainActivity.kt` — gerar UIs compostas no mesmo padrão.
- Modelo de domínio: `Product` em `domain/model/Product.kt` (propriedade derivada `totalPrice`). Quando editar, preserve `data class` e propriedades opcionais (`originalPrice`, `originalName`).
- Interface: `ShoppingRepository` (ver métodos `createSession`, `getSessionFlow`, `addProduct`, `getTotalSpent`) — mantenha compatibilidade de assinatura ao implementar/alterar.

Boas práticas específicas e limitações detectadas
- Ao alterar o schema do Room (se houver), atualize versões e migrações; o projeto usa KSP para Room (ksp dependency em `build.gradle.kts`).
- Instrumented tests requerem infraestrutura (emulador/adb). Evite executar `connectedAndroidTest` sem dispositivo.
- Alterações no tema/recursos: arquivos em `res/values` e `ui/theme` controlam aparência; prefira sempre testar Compose Preview em `MainActivity` ou arquivos de UI.

O que o agente pode fazer automaticamente
- Gerar implementations de ViewModel/Repository com coroutines + Flow seguindo as assinaturas em `ShoppingRepository`.
- Criar composables simples seguindo o padrão de `Greeting` e `MercadoappTheme`.
- Atualizar dependências no `app/build.gradle.kts` somente ao propor versões compatíveis com Kotlin 1.9+/Compose BOM.

Referências rápidas (arquivos para abrir)
- `app/src/main/java/com/mercadoapp/MainActivity.kt`
- `app/src/main/java/com/mercadoapp/MercadoApp.kt`
- `app/src/main/java/com/mercadoapp/domain/model/Product.kt`
- `app/src/main/java/com/mercadoapp/domain/repository/ShoppingRepository.kt`
- `app/build.gradle.kts`, `settings.gradle.kts`, `AndroidManifest.xml`

Perguntas para você (feedback)
- Há convenções não-digitadas aqui (nomenclatura de branches, CI, flutters/feature flags)?
- Quer que eu adicione exemplos de snippets automáticos (ViewModel/Repository) baseados em `ShoppingRepository`?

Fim — Repasse as áreas que deseja expandir e eu ajusto o arquivo.
