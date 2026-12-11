# Uchiha Ultimate

Expansão para o **Narutoto 0.4.1** (Minecraft 1.20.1, Forge 47.x). Um único JAR com três mods integrados:

| Mod id | Origem | Papel |
|---|---|---|
| `uchiha_ultimate` | novo | NPC do Obito, mixins (Kamui para todos os Mangekyous, remoção dos drops de olhos), persistência |
| `edotensei` | Extração de Olhos 1.4.x | **sistema central de olhos** (`PlayerEyes`, `EyeManager`, `MangekyouBridge`) |
| `narutoto_mangekyou` | addon Mangekyou 2.9.x | implantes, habilidades, Susanoos, Rinne Sharingan, Amaterasu |

> Remova da pasta `mods` os JARs antigos de Extração de Olhos, Mangekyou, obito-manguekyou e Narutoto-Obito-Powers-Unlocked.
> Este JAR substitui todos (o Narutoto original continua necessário).

## Como compilar pelo GitHub Actions
1. Crie um repositório e envie **toda** esta pasta, incluindo `libs/narutoto-0_4_1-forge.jar` (~48 MB, abaixo do limite de 100 MB do GitHub) e `.github/workflows/build.yml`.
2. O workflow roda a cada push em `main`/`master` ou manualmente (*Actions → Build Uchiha Ultimate → Run workflow*).
3. Baixe o artefato `uchiha-ultimate` (o JAR) na página da execução. Erros de compilação aparecem no log.
O JAR do Narutoto fica em `libs/` e é usado só para compilar (`compileOnly`), nunca é empacotado.

## Esta versão NÃO foi compilada nem testada no jogo
Todo o código foi escrito e revisado estaticamente. Veja "Estado" abaixo.
