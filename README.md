![Platform](https://img.shields.io/badge/platform-Android-green) 
[![Tests](https://github.com/gabriel-secchi/SolarSelf/actions/workflows/unit_tests.yml/badge.svg)](https://github.com/gabriel-secchi/SolarSelf/actions) 
[![codecov](https://codecov.io/github/gabriel-secchi/SolarSelf/graph/badge.svg?token=I1IJIHBMBY)](https://codecov.io/github/gabriel-secchi/SolarSelf)

# Solar Self 🌞

### Sobre o App 📱
Este é um aplicativo desenvolvido em **Kotlin** para dispositivos **Android** e serve para fazer o monitoramento de alguns dados de estações de geração de energia solar que utilizam inversores da marca **[Solis](https://www.soliscloud.com/)**.

Atualmente está disponível os seguintes dados
- Widget com dados de carga em tempo real;
- Card e grágico de barra com a carga mensal, podendo selecionar o mês de referência;
- Card e gráfico de barra com a carga por período, podendo selecionar o período desejado para visualização dos dados.

Acessar app na loja aqui 👉🏼 **[Solar Self](https://play.google.com/store/apps/details?id=com.gma.solarself&pcampaignid=web_share)**.
<br><br>

### Compilação release e otimização DEX
A release usa R8 para reduzir, otimizar e ofuscar o código, além de reduzir recursos. Gere o bundle com `.\gradlew.bat :app:bundleRelease`; o arquivo fica em `app\build\outputs\bundle\release\app-release.aab`. Guarde o `app\build\outputs\mapping\release\mapping.txt` correspondente a cada versão para interpretar falhas. O bundle também inclui o mapeamento e os metadados `r8.json`.
Para medir o bundle, use o [Android CLI](https://developer.android.com/tools/agents/android-cli) com `android analyze app\build\outputs\bundle\release\app-release.aab`. Confira as métricas do bundle enviado no App bundle explorer do Play Console. Antes de publicar, teste a atualização a partir da versão anterior, incluindo dados Realm, conexão com a API, gráficos e tarefas agendadas do widget.

### Como Usar 👉🏼📱
Este app utiliza a API de monitoramento do Solis Cloud.
Então, para utilizar o App você precisa de 3 informações de acesso à API da Solis Cloud que são:
- Url da API
- Id da API
- Chave da API

Estas informações ficam disponíveis dentro da sua conta na Solis Cloud, dentro do **Menu** de configurações na aba **Gerenciamento de API** <br>
![solis_cloud_menu](readme_data/images/solis_cloud_menu_gerenciamento.png) <br>

Caso você não tenha acesso a este **menu**, basta abrir uma solicitação de acesso ao menu para o suporte do Solis Cloud em [Solis Cloud Support](https://solis-service.solisinverters.com/pt-BR/support/tickets) <br>
Feito isso dento do menu mencionado acima estará disponível para você ativar a API e ativando ela estará disponível as chaves de acesso para utilização no aplicativo.<br>
![solis_cloud_api_keys](readme_data/images/solis_cloud_api_keys.png) <br>

Feito isso e tendo essas informações em mão o acesso ao monitoramento atravéz do app já está concluido.
<br><br>

### Screenshots 📷
![app_login](readme_data/images/app_login.jpeg) ![app_home](readme_data/images/app_home.jpeg) ![app_config](readme_data/images/app_configuracao.jpeg) ![app_widget](readme_data/images/app_widget.jpeg)
<br><br>

## Política de privacidade
👉🏼 [Política de privacidade](readme_data/PRIVACY_POLICY.md)
