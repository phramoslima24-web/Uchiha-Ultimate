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

## Instalação — importante
Remova da pasta `mods` o `edotensei-1.1.0.jar` (Edo Tensei antigo) e qualquer JAR antigo de Extração de Olhos, Mangekyou ou Obito.
O Uchiha Ultimate já contém o Edo Tensei completo (Hashirama, Tobirama, Hiruzen, **Madara** e **Shisui**, seringa, papel e pergaminho)
com o mesmo ID `edotensei`; deixar os dois causa o erro "Found duplicate mods".
Madara e Shisui agora não largam o implante direto ao morrer: os olhos deles só saem pela Extração de Olhos.


## Correção do crash do renderizador do Obito

O registro do renderer agora usa diretamente `UuRegistry.OBITO_NPC.get()` com o tipo
genérico `EntityType<ObitoNpcEntity>`. Foi removida a busca manual em
`ForgeRegistries.ENTITY_TYPES` seguida de cast não verificado. Essa busca/cast
podia associar `ObitoNpcRenderer` a uma entidade que não era Obito (o crash
report mostrou `minecraft:pig`, nome `Porco`), causando `ClassCastException`
em `ObitoNpcModel.getModelResource`.

Se o registro do NPC não estiver disponível, o código agora registra um erro
e não associa o renderer a outra entidade. A dependência de compilação GeckoLib
também foi alinhada à versão 4.8.4 do ambiente informado.

**Validação:** a alteração foi revisada estaticamente. Este ambiente não possui
Gradle instalado e não foi possível executar `gradle clean build`; portanto,
a compilação e o teste dentro do Minecraft ainda precisam ser confirmados no
GitHub Actions e no jogo.
