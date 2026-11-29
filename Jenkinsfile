// Jenkins pipeline: checkout -> run tests -> publish Allure report -> quality gate.
// Needs on the Jenkins machine: JDK 17 + Maven (Manage Jenkins > Tools, names below)
// and the "Allure Jenkins Plugin" with an Allure Commandline tool installed.
pipeline {
    agent any

    tools {
        jdk   'jdk17'
        maven 'maven3'
    }

    parameters {
        choice(name: 'SUITE',   choices: ['smoke', 'regression', 'api', 'ui'], description: 'Which TestNG suite to run')
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge'],        description: 'Browser for UI tests')
    }

    triggers {
        pollSCM('H/5 * * * *')   // check Git every 5 min -> smoke run on new commits
        cron('H 2 * * *')        // nightly run at ~02:00
    }

    options {
        timeout(time: 60, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    stages {
        stage('Checkout') {
            steps { checkout scm }
        }

        stage('Run tests') {
            steps {
                script {
                    def cmd = "mvn -B clean test -Dsuite=${params.SUITE} -Dbrowser=${params.BROWSER} -Dheadless=true"
                    if (isUnix()) { sh cmd } else { bat cmd }
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
            allure includeProperties: false, results: [[path: 'target/allure-results']]
            archiveArtifacts allowEmptyArchive: true,
                    artifacts: 'target/execution-times.csv, target/logs/*.log, target/screenshots/*.png'
        }
        success { echo 'QUALITY GATE PASSED - build can move forward' }
        failure { echo 'QUALITY GATE FAILED - fix the failing tests before release' }
    }
}
