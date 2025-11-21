# Praktikum 9

### Nomor 1
#### Sidating App

- **BE1**
![alt text](image.png)
![alt text](image-1.png)

- **BE2**
![alt text](image-7.png)
![alt text](image-8.png)


- **Cross BE1-BE2**
![alt text](image-10.png)
![alt text](image-9.png)


- **FE**
![alt text](image-3.png)

#### TI

- **BE**
![alt text](image-2.png)

- **FE**
![alt text](image-4.png)
### Nomor 2

Pipeline ini memiliki 3 stage yang berjalan secara berurutan:

![alt text](image-5.png)

**1. Build Stage**
- Menggunakan Node.js 20 untuk build aplikasi Vue
- Menjalankan `npm ci` untuk install dependencies
- Menjalankan `npm run build` untuk kompilasi aplikasi
- Menyimpan hasil build (folder `dist/`) sebagai artifact selama 1 jam

**2. Docker Push Stage**
- Login ke Docker registry menggunakan credentials dari environment variables
- Build Docker image dengan build argument `VITE_API_URL` untuk konfigurasi backend URL
- Tag image dengan commit SHA (`$CI_COMMIT_SHORT_SHA`)
- Push image ke Docker registry

**3. Deploy Stage**
- Koneksi ke EC2 instance via SSH menggunakan private key
- Replace placeholder `REPLACE_ME_TAG` pada deployment.yaml dengan image tag yang actual
- Copy file Kubernetes manifests (deployment, service, ingress) ke EC2
- Apply semua manifests ke K3s cluster menggunakan kubectl
- Aplikasi akan ter-deploy dan accessible melalui ingress yang telah dikonfigurasi

**Environment Variables yang Diperlukan:**
- `DOCKER_USERNAME` & `DOCKER_PASSWORD`: Credentials Docker registry
- `DOCKER_IMAGE_NAME`: Nama Docker image
- `VITE_API_URL`: URL backend API
- `EC2_SSH_KEY`: Private key untuk SSH ke EC2
- `EC2_HOST` & `EC2_USER`: Informasi koneksi EC2 instance

### Nomor 3

**Pipeline CI/CD Improvement**
![alt text](image-6.png)

Pipeline yang sudah ada dapat ditingkatkan dengan menambahkan beberapa stage:

```yaml
stages:
  - test          
  - build
  - docker-push
  - deploy
  - monitoring   

test:
  stage: test
  image: node:20
  script:
    - npm ci
    - npm run test:unit    
    - npm run lint         
```

**Improvements yang dilakukan:**
1. **Test Stage**: Menjalankan unit test, E2E test, dan linting sebelum build untuk memastikan kualitas kode
2. **Coverage Report**: Menampilkan code coverage hasil testing
3. **Monitoring Stage**: Dapat ditambahkan untuk health check aplikasi setelah deploy

### Nomor 4

**Penggunaan Elastic IP vs Instance IP**

Elastic IP digunakan karena memberikan beberapa keuntungan:

1. **IP Address Tetap**: Elastic IP adalah static IP yang tidak berubah meskipun instance di-stop atau di-restart
2. **High Availability**: Jika instance gagal, Elastic IP dapat dipindahkan ke instance backup tanpa mengubah DNS atau konfigurasi client
3. **Portability**: Elastic IP dapat dipindahkan antar instance dalam region yang sama
4. **Professional**: Memberikan kesan lebih profesional dengan IP yang konsisten

**Jika tidak menggunakan Elastic IP:**
- Setiap kali instance restart, public IP akan berubah
- Perlu update DNS record setiap kali IP berubah
- Client/user akan kehilangan akses hingga DNS propagation selesai
- Tidak cocok untuk production environment

### Nomor 5

**Perbedaan Docker dan Kubernetes**

**Docker:**
- Container runtime untuk menjalankan aplikasi dalam isolated environment
- Fokus pada packaging dan running single containers
- Docker Compose untuk orchestration sederhana (single host)
- Cocok untuk development dan small-scale deployment

**Kubernetes:**
- Container orchestration platform untuk manage multiple containers
- Fokus pada deployment, scaling, dan management di cluster level
- Fitur: auto-scaling, load balancing, self-healing, rolling updates
- Cocok untuk production dan large-scale deployment

**Pada praktikum ini:**
- Docker digunakan untuk containerize aplikasi (build image)
- Kubernetes (K3s) digunakan untuk orchestration dan deployment di production

### Nomor 6

**Proses Paling Penting dalam Pipeline**

Proses paling penting adalah **Deploy Stage** karena:

1. **Deployment ke Production**: Tahap ini membuat aplikasi accessible oleh end-users
2. **Infrastructure as Code**: Mengaplikasikan Kubernetes manifests yang mendefinisikan desired state
3. **Zero-Downtime Deployment**: Kubernetes rolling update memastikan aplikasi tetap available
4. **Automation**: Menghilangkan manual deployment yang error-prone

**Mengapa penting:**
- Jika deploy gagal, aplikasi tidak ter-update meskipun build berhasil
- Deploy stage memastikan consistency antara code dan running application
- Menggunakan kubectl untuk apply changes ke cluster secara declarative

### Nomor 7

**Penjelasan 5 File Konfigurasi Kubernetes**

**File di folder k8s:**

1. **deployment.yaml**
   - Mendefinisikan Pod template dan ReplicaSet
   - Mengatur image container, environment variables, resources (CPU/memory)
   - Menentukan replicas untuk high availability
   - Rolling update strategy untuk zero-downtime deployment

2. **service.yaml**
   - Membuat stable network endpoint untuk Pods
   - Load balancing traffic ke multiple Pod replicas
   - Internal DNS name untuk service discovery
   - Type: ClusterIP (internal) atau LoadBalancer (external)

3. **ingress.yaml**
   - HTTP/HTTPS routing ke services
   - Domain-based atau path-based routing rules
   - SSL/TLS termination
   - Single entry point untuk multiple services

**File di .gitlab-ci.yml:**

4. **secret.yaml**
   - Menyimpan sensitive data (passwords, API keys, tokens)
   - Base64 encoded untuk security
   - Mounted sebagai environment variables atau files ke Pods
   - Digunakan untuk database credentials, Docker registry credentials, dll

5. **config.yaml (ConfigMap)**
   - Menyimpan non-sensitive configuration data
   - Application settings, feature flags, URLs
   - Decoupling configuration dari image
   - Dapat di-update tanpa rebuild image

### Nomor 8

**Start on Restart - Docker & Kubernetes**

**Docker (docker-compose.yaml):**
```yaml
services:
  postgres:
    restart: "no"
```

- `restart: "no"` = Container tidak akan restart otomatis
- `restart: "always"` = Selalu restart, bahkan setelah server reboot
- `restart: "unless-stopped"` = Restart kecuali di-stop manual
- `restart: "on-failure"` = Hanya restart jika exit code error

**Kubernetes (deployment.yaml):**
```yaml
spec:
  restartPolicy: Always
```

- `Always` (default) = Kubelet akan selalu restart container yang crashed
- `Never` = Tidak restart container yang terminated
- `OnFailure` = Hanya restart jika exit code non-zero

**Penerapan pada sistem:**

Docker menggunakan `restart: "no"` karena:
- Untuk development/testing, kita ingin manual control
- Menghindari infinite restart loop jika ada configuration error
- Resource saving saat development

Kubernetes menggunakan `restartPolicy: Always` karena:
- Production environment memerlukan high availability
- Self-healing capability untuk maintain desired state
- Automatic recovery dari failures
- Menjaga aplikasi tetap running 24/7

### Nomor 9

**Keuntungan Kubernetes vs Docker Run**

**Kubernetes:**
1. **Orchestration**: Manage multiple containers across multiple nodes
2. **Auto-scaling**: Horizontal Pod Autoscaler (HPA) berdasarkan CPU/memory usage
3. **Load Balancing**: Automatic traffic distribution ke healthy pods
4. **Self-healing**: Automatic restart failed containers, replace unhealthy nodes
5. **Rolling Updates**: Zero-downtime deployment dengan gradual rollout
6. **Service Discovery**: Internal DNS untuk inter-service communication
7. **Configuration Management**: ConfigMaps dan Secrets untuk centralized config
8. **Resource Management**: CPU/memory limits dan requests per container
9. **Declarative Configuration**: Infrastructure as Code dengan YAML manifests
10. **Multi-tenancy**: Namespaces untuk isolate resources

**Docker Run (Single Server):**
- Manual container management
- No automatic scaling
- Single point of failure
- Manual load balancing setup required
- Downtime saat update
- Manual service discovery configuration

**Untuk production environment**, Kubernetes memberikan:
- High availability dan fault tolerance
- Scalability untuk handle traffic spikes
- Simplified deployment process
- Better resource utilization
- Professional enterprise-grade orchestration

### Nomor 10

**Perbedaan Service Types di Kubernetes**

**1. ClusterIP (Default)**
- Internal IP hanya accessible dalam cluster
- Digunakan untuk: Internal microservices communication
- Contoh: Backend service yang hanya dipanggil oleh frontend
```yaml
type: ClusterIP
```

**2. NodePort**
- Expose service pada static port di setiap Node
- Accessible dari luar cluster via `<NodeIP>:<NodePort>`
- Port range: 30000-32767
- Digunakan untuk: Development, testing, atau small deployment
```yaml
type: NodePort
nodePort: 30080
```

**3. LoadBalancer**
- Provision external load balancer (cloud provider)
- Mendapat external IP dari cloud (AWS ELB, GCP Load Balancer)
- Automatic traffic distribution
- Digunakan untuk: Production service yang perlu external access
```yaml
type: LoadBalancer
```

**Pilihan untuk Praktikum Ini: ClusterIP**

Menggunakan ClusterIP karena:
1. **Ingress Controller**: Menggunakan Ingress untuk routing external traffic
2. **Single Entry Point**: Ingress lebih flexible untuk HTTP/HTTPS routing
3. **Cost Effective**: Tidak perlu LoadBalancer untuk setiap service
4. **Path-based Routing**: Ingress dapat route berdasarkan domain/path
5. **SSL Termination**: Ingress handle HTTPS certificates centrally

**Architecture:**
```
Internet → Ingress Controller → Ingress → ClusterIP Service → Pods
```

ClusterIP + Ingress adalah best practice untuk web applications karena:
- Efficient resource usage
- Centralized routing rules
- Easy SSL/TLS management
- Support multiple services dengan single load balancer

### Nomor 11

**Key Learnings:**

1. **Automation Benefits**
   - Mengurangi human error dari manual deployment
   - Consistent deployment process setiap kali
   - Faster time to production (dari commit sampai deploy < 10 menit)
   - Reproducible builds dengan versioning

2. **Infrastructure as Code**
   - Kubernetes manifests sebagai single source of truth
   - Version control untuk infrastructure changes
   - Easy rollback jika ada issues
   - Documentation through code

3. **DevOps Culture**
   - Developer dapat deploy sendiri tanpa dependency ke ops team
   - Faster feedback loop untuk bug fixes
   - Continuous delivery mindset
   - Collaboration antara development dan operations

4. **Best Practices**
   - Separate environments (dev, staging, production)
   - Environment-specific configurations dengan ConfigMaps/Secrets
   - Image tagging dengan commit SHA untuk traceability
   - Health checks dan readiness probes untuk reliability

**Penerapan di Proyek Lain:**

CI/CD dapat diterapkan pada berbagai jenis proyek:

1. **Microservices Architecture**
   - Independent deployment per service
   - Faster development cycles
   - Easier scaling per service needs

2. **Mobile App Backend**
   - API versioning dengan Kubernetes
   - Blue-green deployment untuk A/B testing
   - Auto-scaling untuk handle traffic spikes

3. **Data Processing Pipelines**
   - Scheduled CronJobs di Kubernetes
   - Stateful applications dengan StatefulSets
   - Persistent storage dengan PersistentVolumes

**Konsep CI/CD Universal:**
- Automated testing sebelum deploy
- Container-based deployment untuk portability
- Infrastructure as Code untuk consistency
- Monitoring dan logging untuk observability
- GitOps workflow untuk audit trail


