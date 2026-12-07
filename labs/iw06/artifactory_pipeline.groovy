// Учебный пример для PHP-проекта с composer.lock и vendor/bin/phpunit.
pipeline {
    agent { label 'php-agent' }
    options {
        timeout(time: 15, unit: 'MINUTES')
    }
    stages {
        stage('Получение и тестирование') {
            steps {
                checkout scm
                sh '''
                    set -eu
                    composer install --no-interaction --prefer-dist
                    ./vendor/bin/phpunit
                '''
            }
        }
        stage('Подготовка архива') {
            steps {
                sh '''
                    set -eu
                    dir="iw06-build-$BUILD_NUMBER"
                    test ! -e "$dir"
                    mkdir -p "$dir/package" "$dir/dist"
                    git archive HEAD | tar -xf - -C "$dir/package"
                    cd "$dir/package"
                    composer install --no-dev --no-interaction --prefer-dist
                    tar -czf ../dist/app.tar.gz .
                    cd ../..
                    sha256sum "$dir/dist/app.tar.gz" > "$dir/dist/app.sha256"
                '''
            }
        }
        stage('Публикация') {
            steps {
                rtServer(
                    id: 'iw06-server',
                    url: 'http://artifactory:8082/artifactory',
                    credentialsId: 'artifactory-training-user'
                )
                rtUpload(
                    serverId: 'iw06-server',
                    buildName: 'iw06-php',
                    buildNumber: "${env.BUILD_NUMBER}",
                    failNoOp: true,
                    spec: """{
                      "files": [{
                        "pattern": "iw06-build-${env.BUILD_NUMBER}/dist/app.tar.gz",
                        "target": "example-repo-local/iw06/${env.BUILD_NUMBER}/",
                        "flat": "true"
                      }]
                    }"""
                )
                rtPublishBuildInfo(
                    serverId: 'iw06-server',
                    buildName: 'iw06-php',
                    buildNumber: "${env.BUILD_NUMBER}"
                )
            }
        }
        stage('Проверка скачанного архива') {
            steps {
                rtDownload(
                    serverId: 'iw06-server',
                    failNoOp: true,
                    spec: """{
                      "files": [{
                        "pattern": "example-repo-local/iw06/${env.BUILD_NUMBER}/app.tar.gz",
                        "target": "iw06-build-${env.BUILD_NUMBER}/download/",
                        "flat": "true"
                      }]
                    }"""
                )
                sh '''
                    set -eu
                    dir="iw06-build-$BUILD_NUMBER"
                    original=$(cut -d ' ' -f 1 "$dir/dist/app.sha256")
                    downloaded=$(sha256sum "$dir/download/app.tar.gz" | cut -d ' ' -f 1)
                    test "$original" = "$downloaded"
                    printf 'SHA-256 исходного и скачанного архивов совпадают: %s\\n' "$original"
                '''
            }
        }
    }
}
