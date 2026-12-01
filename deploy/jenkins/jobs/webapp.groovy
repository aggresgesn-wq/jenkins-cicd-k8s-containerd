// 与 145 现网 webapp Job 对齐：Gitea 源码 + 根目录 Jenkinsfile。
pipelineJob('webapp') {
    description('Gitea -> Jenkins -> nerdctl/BuildKit -> ACR -> K8s')
    keepDependencies(false)
    definition {
        cpsScm {
            scm {
                git {
                    remote {
                        url('http://192.168.80.137:3000/tanchenrui/webapp.git')
                    }
                    branch('*/main')
                }
            }
            scriptPath('Jenkinsfile')
            lightweight(true)
        }
    }
}
