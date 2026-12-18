# Enois Kotlin — Timeline de Desenvolvimento

## Fase 0: Fundação (13-16 Dez 2026) ✅

Scaffold do projeto Android multi-módulo.

**Feito:**
-> Projeto Gradle multi-módulo (28 módulos: app + 9 core + 18 feature stubs)
-> Gradle 9.9.4, AGP 9.3.0, Kotlin 2.4.10, KSP 2.3.15, Hilt 2.61, compileSdk 37
-> core:common (Resource, ApiError, PageResponse)
-> core:theme (Boteco light/dark, tipografia, espacamento)
-> core:network (Retrofit, OkHttp, AuthInterceptor, HeadersInterceptor, SessionManager)
-> core:ui (EnoisButton, EnoisInput, EnoisCard, EnoisAvatar, EnoisSkeleton, LoadingScreen)
-> core:database (Room placeholder), core:datastore (UserPreferences)
-> CI GitHub Actions (build + test + lint) — verde
-> App roda no emulador Pixel 9 Pro (Android 35)

**Versoes confirmadas no CI:**
Gradle 9.9.4, AGP 9.3.0, Kotlin 2.4.10, KSP 2.3.15, Hilt 2.61,
Compose BOM 2026.09.00, compileSdk 37, hilt-navigation-compose 1.4.0

---

## Fase 1: Auth e Onboarding (16-17 Dez 2026) ✅

Autenticação completa contra o backend QA.

**Feito:**
-> feature:auth módulo completo (data + domain + UI layers)
-> DTOs, Retrofit API (13 endpoints), domain models, repository, 8 use cases
-> TokenExtractorInterceptor (extrai sessão de Set-Cookie e X-Session-Token)
-> SessionManager com refreshToken, refreshExpiresAt, userId
-> AuthScreen unificada (login + signup com tab selector pill)
-> SocialLoginButtons (Google, LinkedIn), OrDivider, EnoisPasswordInput, EnoisPill, ErrorBanner
-> SplashScreen (verifica sessão → Welcome ou Home)
-> WelcomeScreen (CTA Criar conta / Entrar)
-> EmailVerificationScreen, ForgotPasswordScreen, ResetPasswordScreen
-> TwoFactorScreen (TOTP e EMAIL)
-> OnboardingScreen (placeholder 2-step)
-> AgeVerificationScreen (placeholder)
-> OAuthHandler (abre browser com URL do provider)
-> Nav graph completo com todas as rotas type-safe
-> Login email+senha funcionando contra QA (testado no emulador)
-> OAuth conectado nos botões (abre fluxo do provider no browser)
-> Testes: 8 AuthViewModel + 3 LoginUseCase + 2 SignupUseCase = 13 testes
-> CI verde

**Pendente (não bloqueia Fase 2):**
-> Cadastrar origem `android://com.socialcoisa.rede` no backend QA (usa origin web temporário)
-> OAuth retorno: sessão criada no browser não volta pro app automaticamente
   Opções: deep link com token no redirect, ou Google Sign-In SDK (Credential Manager)
-> Backend: retornar sessionToken no body do login (além do cookie) para mobile
-> Onboarding real: seleção de tópicos + starter pack (API /onboarding/starter-pack)
-> Captcha: backend QA usa CHALLENGE mode, mobile não implementa o desafio matemático ainda
-> Signup: campo de data de nascimento (DateTextInput com máscara dd/mm/yyyy)
-> RefreshAuthenticator: implementar POST /auth/refresh real (hoje limpa sessão no 401)

**Correções aplicadas durante a fase:**
-> baseUrl trailing slash (Retrofit exige)
-> URL do backend: enois-qa.b7cloud.tech (frontend) → enois-api-qa.b7cloud.tech (backend)
-> Error handling: parse ApiError do error body em respostas não-2xx
-> Gradle cache corrompido: clean resolve

---

## Fase 2: Feed e Posts (17 Dez 2026) ✅

Feed funcional com posts reais do backend QA.

**Feito:**
-> feature:feed módulo completo (data + domain + UI layers)
-> DTOs (PostDto, CommentDto, FeedResponseDto, requests)
-> FeedApi Retrofit (11 endpoints: feed, posts, comments, reactions, saves)
-> Domain models (Post, Comment, PostType, FeedTab, ReactionType, Media)
-> Repository + 7 use cases + DI module
-> PostCard (autor, conteúdo, media grid, contadores, actions bar)
-> FeedScreen com LazyColumn, infinite scroll (sentinel), pull-to-refresh, 4 tabs
-> PostDetailScreen com lista de comentários e composer
-> PostComposerSheet (BottomSheet com seletor de tipo e campo de texto)
-> ReactionPicker (grid de 12 emojis com toggle)
-> Share nativo (Intent.ACTION_SEND com URL do post)
-> ComposerLauncher (avatar + botão "Publicar")
-> Optimistic updates para reações e saves
-> Nav graph: HomeRoute → FeedScreen, PostDetailRoute → detail
-> Testes: GetFeedUseCase (2) + FeedViewModel (8) = 10 testes
-> CI verde

**Polimentos aplicados pós-plano:**
-> Padding status bar no feed (WindowInsets.statusBars)
-> ReactionSummary: "3 reações" em vez de "3" solto
-> PostDetail: TopAppBar com cor, padding, dividers sutis
-> ReactionPicker integrado (toca coração → abre seletor de 12 emojis)
-> ReactionsDialog "Quem reagiu" (tabs por emoji + lista de users com avatar)

**Pendente (não bloqueia Fase 3):**
-> Upload de mídia (signed URLs + file upload para CDN)
-> Rich text rendering (Markdown, @menções, links clicáveis)
-> Link preview (OG tags)
-> Video player real (placeholder com ícone play)
-> Polls (enquetes)
-> Drafts e posts agendados
-> Reposts com opinião
-> Scroll restoration ao voltar do detail
-> Share nativo (botão conectado mas falta wiring no FeedScreen)

---

## Fase 3: Perfil e Identidade — PRÓXIMA

8 telas: Meu perfil, perfil de outro, editar perfil, fotos, perfil profissional, troca de contexto, selos.

---

## Referência Rápida

**Backend QA:** https://enois-api-qa.b7cloud.tech/api/
**Frontend QA:** https://enois-qa.b7cloud.tech/
**Repo:** https://github.com/PEDRONCIOOO/enois-kotlin
**CI:** GitHub Actions (push to main → build + test + lint)
**Emulador:** Pixel 9 Pro, Android 35, x86_64, 1080x2400 420dpi
