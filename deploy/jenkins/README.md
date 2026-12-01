# Jenkins 安装与配置（与 145 现网对齐）

本目录是 145 (`k8s-master`) 上实际运行的 Jenkins 配置导出，已脱敏。现网是 **raw manifest** 部署，不是 Helm。

## 文件

| 文件 | 用途 |
| --- | --- |
| `deployment.yaml` | Jenkins Controller：`2.541.1-lts-jdk17`、JAVA_OPTS、PVC、初始化脚本挂载、SA `jenkins` |
| `service.yaml` | NodePort `30080` → 8080 |
| `pvc.yaml` | `jenkins-home` 10Gi，StorageClass `statefu-nfs` |
| `rbac.yaml` | SA `jenkins` + Role/RoleBinding `jenkins-agent-manager` |
| `configmap-init.yaml` | 首次启动创建 admin；密码从 Secret `jenkins-admin` 注入 |
| `jcasc/jenkins.yaml` | 与现网 Cloud 对齐的 JCasC 片段（新环境参考） |
| `jobs/webapp.groovy` | 与现网 `webapp` Job 对齐的 Job DSL（Gitea + 根目录 Jenkinsfile） |
| `values.yaml` | 可选 Helm values，**未用于现网**，与 raw manifest 二选一 |

## 部署顺序

```bash
kubectl create namespace jenkins --dry-run=client -o yaml | kubectl apply -f -

# admin 密码只存在 Secret 中
kubectl -n jenkins create secret generic jenkins-admin \
  --from-literal=password="$(openssl rand -base64 24)" \
  --dry-run=client -o yaml | kubectl apply -f -

kubectl apply -f deploy/jenkins/rbac.yaml
kubectl apply -f deploy/jenkins/pvc.yaml
kubectl apply -f deploy/jenkins/configmap-init.yaml
kubectl apply -f deploy/jenkins/deployment.yaml
kubectl apply -f deploy/jenkins/service.yaml

kubectl -n jenkins rollout status deployment/jenkins --timeout=300s
kubectl -n jenkins get pods,svc
```

访问：`http://<node-ip>:30080`，账号 `admin`，密码取 `jenkins-admin` Secret。

## 现网与模板的差异

- 现网 Cloud 的 `jenkinsUrl` 临时用了 ClusterIP（`http://10.96.68.92:8080`）；`jcasc/jenkins.yaml` 改为推荐值 Service DNS `http://jenkins.jenkins.svc.cluster.local:8080`，DNS 污染时先修 CoreDNS；
- 现网 Deployment 未设置 `serviceAccountName`，本仓库固定为 `jenkins`，与 `rbac.yaml` 配套；
- 现网 `configmap-init` 里是明文 `admin/123456`，本仓库改为从 `JENKINS_ADMIN_PASSWORD` 读取；
- 现网 Job 由 UI/API 创建，`jobs/webapp.groovy` 是等价的 Job DSL；
- `jobs/webapp-pipeline.groovy` 是早期 GitHub 版模板，现网未使用。

## 相关

- 流水线与 ACR 推送：[docs/JENKINS-PIPELINE.md](../../docs/JENKINS-PIPELINE.md)
- 界面截图：[docs/JENKINS-UI.md](../../docs/JENKINS-UI.md)
