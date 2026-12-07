# Практикум: публикация и продвижение артефактов

## Подготовка

Сначала выполните [настройку Jenkins и Artifactory](jenkins_artifactory_practicum.md). Примеры изменяют данные в Artifactory: используйте отдельный учебный стенд и два локальных Generic-репозитория `training-generic` и `training-release`. Первый — источник, второй — назначение продвижения. Нужны права на публикацию в оба репозитория, чтение исходного артефакта и запись build info. В production разделите публикацию и продвижение между разными учётными записями и добавьте обязательное согласование.

**Важно:** описанный в настройке JFrog Plugin (`jfrog`) не предоставляет шаги `rtUpload` и `rtPromote`. Для первого примера дополнительно установите совместимый [Artifactory Plugin](https://plugins.jenkins.io/artifactory/) с ID `artifactory`, проверьте его требования к Jenkins и зависимости. Шаги и параметры могут отличаться между версиями; сверяйте их через Pipeline Syntax установленного Jenkins. Для примеров нужны Linux-агент, `sh` и `tar`.

Пример собирает учебный архив, а не Maven SNAPSHOT. Он публикует build info и копирует уже собранный файл без пересборки. Автоматическое продвижение здесь демонстрационное; для реального релиза перед ним нужны проверки и согласование.

## Declarative Pipeline с Artifactory Plugin

Создайте в Jenkins credential типа **Username with password** с ID `artifactory-training-user`: пользователь — сервисная учётная запись, пароль — её действующий access token, если выбранная конфигурация Artifactory поддерживает такой способ аутентификации. При необходимости используйте поддерживаемый стендом пароль. Credential должен быть доступен заданию. Плагин получает секрет через `credentialsId`, а не из Jenkinsfile; значение секрета в конвейер не подставляется.

В Pipeline script замените URL `https://artifactory.example.com/artifactory` на URL своего Artifactory. `training-server` — локальный ID конфигурации для `rtServer`, `training-generic` и `training-release` — имена созданных репозиториев. `training-plugin-demo` — имя build info, `BUILD_NUMBER` — номер текущего задания Jenkins. Используйте отдельное имя build info для каждого задания, чтобы номера разных jobs не пересекались.

```groovy
pipeline {
    agent any
    options {
        timeout(time: 10, unit: 'MINUTES')
    }
    stages {
        stage('Build') {
            steps {
                sh '''
                    set -eu
                    mkdir -p dist input
                    printf 'Training artifact\\n' > input/readme.txt
                    tar -czf dist/training.tar.gz -C input readme.txt
                '''
                archiveArtifacts artifacts: 'dist/training.tar.gz', fingerprint: true
            }
        }
        stage('Publish') {
            steps {
                rtServer(
                    id: 'training-server',
                    url: 'https://artifactory.example.com/artifactory',
                    credentialsId: 'artifactory-training-user'
                )
                rtBuildInfo(
                    buildName: 'training-plugin-demo',
                    buildNumber: "${env.BUILD_NUMBER}",
                    captureEnv: true,
                    includeEnvPatterns: ['BUILD_NUMBER']
                )
                rtUpload(
                    serverId: 'training-server',
                    buildName: 'training-plugin-demo',
                    buildNumber: "${env.BUILD_NUMBER}",
                    failNoOp: true,
                    spec: """{
                      "files": [{
                        "pattern": "dist/training.tar.gz",
                        "target": "training-generic/plugin/${env.BUILD_NUMBER}/"
                      }]
                    }"""
                )
                rtPublishBuildInfo(
                    serverId: 'training-server',
                    buildName: 'training-plugin-demo',
                    buildNumber: "${env.BUILD_NUMBER}"
                )
            }
        }
        stage('Promote training build') {
            steps {
                rtPromote(
                    serverId: 'training-server',
                    buildName: 'training-plugin-demo',
                    buildNumber: "${env.BUILD_NUMBER}",
                    sourceRepo: 'training-generic',
                    targetRepo: 'training-release',
                    status: 'Released',
                    copy: true,
                    includeDependencies: false,
                    failFast: true
                )
            }
        }
    }
}
```

Ожидаемый результат: сборка Jenkins завершается успешно; архив виден в исходном и целевом репозиториях, build info `training-plugin-demo` содержит загруженный артефакт и запись о продвижении. Проверьте путь и контрольные суммы в интерфейсе Artifactory. `copy: true` сохраняет исходную копию.

Для сбора окружения здесь используется `rtBuildInfo` с `captureEnv`, а не несуществующий шаг `rtCollectEnv`. Разрешён только `BUILD_NUMBER`: не добавляйте секреты в этот список. Перед применением на реальном стенде убедитесь, что установленная версия плагина корректно применяет фильтр, и проверьте опубликованные метаданные. По умолчанию лучше не собирать окружение вовсе.

`archiveArtifacts` хранит архив у Jenkins и связывает его с запуском; `rtUpload` публикует его в Artifactory. Это независимые копии с разными правами и политиками хранения: первая не заменяет вторую.

## Альтернатива: JFrog CLI

На доверенном Linux-агенте установите JFrog CLI и безопасно настройте соединение с ID `training` в отдельном защищённом CLI home; не записывайте токен в Git или параметры команд. У сервисной учётной записи нужны перечисленные выше права. Ниже выполняется **отдельная** сборка: не запускайте её с именем и номером уже опубликованной сборки из первого примера. Замените номер `42` на уникальный для `training-cli-demo`.

```bash
set -eu
mkdir -p dist input
printf 'CLI training artifact\n' > input/readme.txt
tar -czf dist/training.tar.gz -C input readme.txt
build_name=training-cli-demo
build_number=42
jf rt upload 'dist/training.tar.gz' "training-generic/cli/${build_number}/" \
  --server-id=training --build-name="$build_name" --build-number="$build_number" --fail-no-op
jf rt build-publish "$build_name" "$build_number" --server-id=training
jf rt build-promote "$build_name" "$build_number" training-release \
  --server-id=training --source-repo=training-generic --copy=true
```

Ожидаемый результат: файл находится в обоих репозиториях и связан с опубликованной сборкой `training-cli-demo/42`. Проверьте наличие целевого файла и контрольную сумму. В Jenkins можно вызывать CLI через JFrog Plugin из предыдущего практикума, но синтаксис его шага `jf` отличается от шагов `rtUpload`.

## Альтернатива: REST API для загрузки

Пример ниже демонстрирует только загрузку файла: REST-запрос сам по себе **не создаёт build info и не продвигает сборку**. Для полного эквивалента потребуются отдельные запросы к API build info и продвижения. Создайте файл `dist/training.tar.gz` по одному из примеров выше. Задайте переменную окружения `ART_TOKEN` безопасным механизмом секретов, например Jenkins Credentials Binding на доверенном агенте. Не включайте трассировку shell и не публикуйте вывод с секретом. `artifactory.example.com` замените на адрес стенда, `training-generic` — на имя репозитория; `rest/42` — отдельный уникальный тестовый путь.

```bash
set -eu
set +x
: "${ART_TOKEN:?ART_TOKEN is required}"
status=$(printf 'header = "Authorization: Bearer %s"\n' "$ART_TOKEN" |
  curl --config - --silent --show-error --output /dev/null --write-out '%{http_code}' \
    --connect-timeout 10 --max-time 120 --upload-file dist/training.tar.gz \
    'https://artifactory.example.com/artifactory/training-generic/rest/42/training.tar.gz')
if [ "$status" != 201 ]; then
  printf 'Upload failed: HTTP %s\n' "$status" >&2
  exit 1
fi
printf 'Upload completed: HTTP %s\n' "$status"
```

Ожидаемый результат — HTTP 201 и файл по указанному пути. Проверяйте TLS и ограничивайте доступ к окружению процесса; `curl --config -` передаёт заголовок через стандартный ввод, а не аргументом командной строки.

## Ошибки, повторы и очистка

- Конвейер ограничен общим таймаутом; ошибка любого шага прекращает выполнение последующих стадий. `failNoOp` не позволяет считать отсутствующий файл успешной загрузкой, а `failFast` останавливает продвижение при ошибке.
- Не повторяйте публикацию или продвижение безусловно: после таймаута сервер мог уже выполнить операцию. Сначала проверьте целевой путь, контрольную сумму, build info и состояние продвижения. Ограниченный retry с задержкой применяйте лишь к проверенно идемпотентной операции и временным сетевым ошибкам.
- HTTP 401 означает проблему аутентификации, 403 — прав или области токена, 404 — адреса или репозитория, 409 — возможный конфликт или несовпадение контрольной суммы. При 5xx и таймаутах проверьте состояние сервера и результат предыдущего запроса до повтора.
- Удаление намеренно не включено в конвейер: учебные данные удаляет ответственный по согласованной политике хранения после проверки. Перед очисткой исключите используемые релизы и сохраните необходимые метаданные и резервные копии.

## Источники и проверка версий

- [Справочник шагов Artifactory Plugin](https://www.jenkins.io/doc/pipeline/steps/artifactory/).
- [Пример продвижения в тестах Artifactory Plugin](https://github.com/jfrog/jenkins-artifactory-plugin/blob/master/src/test/resources/integration/pipelines/declarative/promote.pipeline).
- [JFrog Plugin и примеры JFrog CLI](https://plugins.jenkins.io/jfrog/).
- [REST API загрузки артефакта](https://docs.jfrog.com/artifactory/reference/deployartifact).
- [Jenkins: защита учётных данных](https://www.jenkins.io/doc/book/security/credentials/).

После обновления Jenkins, плагинов, CLI или Artifactory сверяйте синтаксис и права с документацией установленных версий и повторно выполняйте проверку на учебном стенде.
