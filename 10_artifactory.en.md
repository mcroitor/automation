# Artifact Storage

- [Artifact Storage](#artifact-storage)
  - [Introduction to Artifact Storage](#introduction-to-artifact-storage)
    - [Registry and Repository](#registry-and-repository)
    - [Artifact Versioning](#artifact-versioning)
  - [Artifact Lifecycle and Promotion](#artifact-lifecycle-and-promotion)
  - [Storage Tools and Technologies](#storage-tools-and-technologies)
    - [JFrog Artifactory](#jfrog-artifactory)
    - [Nexus Repository](#nexus-repository)
    - [GitHub Packages](#github-packages)
    - [Harbor and Cloud Registries](#harbor-and-cloud-registries)
    - [Comparison and Selection Criteria](#comparison-and-selection-criteria)
  - [Storage Architecture and Resilience](#storage-architecture-and-resilience)
  - [Retention, Cleanup, and Quotas](#retention-cleanup-and-quotas)
  - [Artifact Security and Scanning](#artifact-security-and-scanning)
  - [Traceability and Metadata](#traceability-and-metadata)
  - [Artifact Storage Best Practices](#artifact-storage-best-practices)
  - [Jenkins and JFrog Artifactory Integration](#jenkins-and-jfrog-artifactory-integration)
  - [Bibliography](#bibliography)
    - [Official Documentation](#official-documentation)
    - [Books](#books)
    - [Standards and Articles](#standards-and-articles)
  - [Glossary](#glossary)

## Introduction to Artifact Storage

A modern CI/CD pipeline consists of stages: build, test, scan, publish, and deploy. Each stage depends on the output of the previous one, so that output must be unambiguously identified. If the project is rebuilt at every stage, the artifact that is tested and deployed is no longer the same one — even for the same commit. Differences in compiler versions, dependencies, and build time make such artifacts non-identical. That is why mature CI/CD follows the “build once, deploy many” principle: an artifact is created once and passed between stages without changing its contents.

Let us agree on the following terms:

- **Artifact** — the result of an automation task that is stored and used by other tasks or people: an executable, an archive, a container image, a test report, or documentation.
- **Build artifact** — an artifact produced by building the project: a JAR or WAR file, a binary, a language package, or a container image. This is what passes checks and reaches production.
- **Package** — an artifact formatted according to an ecosystem’s rules and containing metadata: name, version, dependencies, and checksum. Packages are convenient to install with a package manager.

CI/CD deals with different artifact types: executables and libraries, archives, container images, Helm charts, npm/Maven/NuGet/PyPI packages, as well as SBOMs (software bills of materials), test reports, coverage, and documentation. Each type has its own naming and storage rules, but the general principles are the same.

Effective artifact management matters for build reproducibility, security, and disk space. Jenkins can store run files (`archiveArtifacts`), build history, and fingerprints. A dedicated manager is usually more convenient for a shared catalog, package management, policies, and metadata; Jenkins capabilities depend on its configuration and plugins. Keep short-lived files on agents and release artifacts in a repository.

Artifact practices fall into several areas:

- centralized storage and architecture;
- versioning and identification;
- lifecycle and promotion;
- retention, cleanup, and quotas;
- security and scanning;
- traceability and CI/CD integration.

These areas define the structure of this chapter: from general concepts and tool selection to lifecycle, operational policies, and practical Jenkins integration.

### Registry and Repository

**Registry** — a service for storing and cataloging artifacts of one standardized type. A registry implements the protocol of a specific ecosystem (npm Registry, PyPI, [Docker Registry](https://distribution.github.io/distribution/spec/api/)) and provides addressing, versioning, and artifact delivery over that protocol.

**Repository** — a universal store for artifacts of different types and formats. It is not tied to a single ecosystem and can hold binaries, archives, documentation, and CI/CD outputs. A repository does not replace version control: source code belongs in Git.

**Artifact manager** — a product that brings together multiple repositories and adds access control, metadata, retention policies, and promotion. Examples include JFrog Artifactory and Sonatype Nexus Repository; GitHub Packages provides package registries within the GitHub ecosystem.

The main differences between a registry and a repository are summarized in the table.

| Criterion | Registry | Repository |
| --- | --- | --- |
| Purpose | Stores artifacts of one standardized type | Stores artifacts of different types universally |
| Protocols and APIs | Strict ecosystem API: npm, Docker Registry HTTP API | Maven, NuGet, Generic HTTP, REST, CLI |
| Content types | Container images, language packages, Helm charts | Binaries, archives, packages, reports, documentation |
| Typical examples | npm Registry, PyPI, Docker Registry, Harbor | JFrog Artifactory, Sonatype Nexus Repository |
| Versioning and metadata | Governed by the ecosystem and limited by the protocol | Flexible: versions, builds, properties, build info, policies |

A useful analogy: Artifactory or Nexus is a company’s universal warehouse, while Docker Registry is a specialized garage for containers, governed by the strict rules of its ecosystem.

The boundary between the concepts is blurred. Artifactory and Nexus can expose the Docker Registry API, and Harbor is a registry enhanced with scanning, access control, and replication. It is therefore more accurate to speak about the role a product plays rather than its type.

### Artifact Versioning

Versioning lets you distinguish one artifact version from another and state exactly what was built, tested, and deployed. Several complementary strategies are used in practice:

- **Semantic Versioning (SemVer)** uses the `MAJOR.MINOR.PATCH` format: `MAJOR` changes for incompatible changes, `MINOR` adds functionality without breaking compatibility, and `PATCH` contains fixes. A pre-release suffix (`1.4.2-rc.1`) marks a preliminary version, while build metadata (`1.4.2+build.42`) carries additional build information; metadata does not affect version comparison.
- **Jenkins build numbering** (`BUILD_NUMBER`) identifies a run within one job; combine it with the job name and Jenkins address to distinguish jobs.
- **Timestamps** (`20261128.42`) sort well and require no coordination, but do not guarantee uniqueness on their own.
- **Git tags and commit SHA** bind an artifact to an exact source state, while a **container image digest** (`sha256:...`) binds it to immutable image content.

| Strategy | When to use | Pros | Cons |
| --- | --- | --- | --- |
| SemVer | Public libraries and packages | Clear compatibility semantics | Requires discipline; does not identify a build |
| Build number | Internal CI builds | Identifies a run within a job | Not unique across jobs or servers |
| Timestamp | Frequent builds and snapshots | Sortable; no coordination needed | Does not guarantee uniqueness on its own |
| Git tag + commit SHA | Source-code traceability | Exact commit binding | Requires tagging discipline; SHA is not human-readable |
| Image digest | Container deployment | Immutable and verifiable | Long and unreadable; requires tooling |

Strategies are usually combined: SemVer gives the release a readable version, the job name and build number identify a Jenkins run, the commit SHA ties it to source code, and the digest pins the exact image content. Compute the version automatically in the pipeline — from the Git tag, build number, and commit hash — rather than entering it manually.

Identifiers are either mutable or immutable. A mutable identifier can be reassigned; an immutable one points to exactly one piece of content. A tag is convenient but mutable: `myapp:1.4.2` can be overwritten, and the same tag will then refer to a different image. Deployment therefore needs an immutable identifier: a digest or a tag protected by an immutable-tag policy in the registry. The `latest` tag is especially dangerous: it changes with every publication and does not tell you which version is running. It is acceptable for local development but not for reproducible deployment.

Maven snapshot versions (`1.4.2-SNAPSHOT`) allow overwriting and are intended for work in progress. Removing the suffix alone does not create a release: build and verify an artifact with release coordinates and a corresponding POM, for example with the [Maven Release Plugin](https://maven.apache.org/maven-release/maven-release-plugin/usage.html). Then promote the verified release artifact without rebuilding, including through staging.

Examples of naming:

- `myapp-1.4.2-20261128.42` — SemVer, date, and build number;
- `libs-release-local/com/example/myapp/1.4.2/myapp-1.4.2.jar` — Maven layout in a release repository;
- `registry.example.com/myapp:1.4.2@sha256:<digest>` — readable tag and immutable digest.

Versioning is tied to [artifact promotion](#artifact-lifecycle-and-promotion): only a verified, immutable version reaches the release repository. It also enables [traceability](#traceability-and-metadata): the version and hash lead to build info, the commit SHA, and the deployment record.

## Artifact Lifecycle and Promotion

An artifact follows a predictable lifecycle: build → test → qualification → promotion → release → deployment → retirement. The point of the cycle is that each stage receives the same artifact, not a rebuild. Each transition is recorded in metadata and confirmed by checks.

During the build stage the artifact is created and build info is recorded. Testing verifies functionality and compatibility. Qualification confirms compliance with environment requirements and acceptance scenarios. Promotion moves the verified artifact to the next repository or environment without rebuilding. Release pins the version and makes it available for deployment. Retirement takes the version out of service.

**Snapshot and release builds.** Snapshot builds go into a snapshot repository: its contents may be overwritten, and versions usually carry the `-SNAPSHOT` suffix. Release artifacts are stored in a release repository and must be immutable: an immutable artifact cannot be replaced after publication, only a new version can be released. Immutability ensures reproducibility: a version or hash always resolves to exactly the content that was tested and deployed.

**Artifact promotion** is the movement or copying of a verified artifact between environments and repositories without rebuilding. The typical chain is development → test → production. Each transition has an approval gate, and permissions are separated: developers publish to development, release engineers promote to test, and operations owners approve production. Direct publication to production from the pipeline is prohibited.

```mermaid
flowchart LR
    A[Build and publish to development] --> B[Test]
    B --> C[Qualification]
    C --> D{Criteria met?}
    D -- no --> E[New build]
    D -- yes --> F[Promote to test]
    F --> G{Release approval}
    G -- rejected --> E
    G -- approved --> H[Release]
    H --> I{Production approval}
    I -- rejected --> E
    I -- approved --> J[Promote to production]
    J --> K[Deploy]
    K --> L[Retire]
```

Promotion criteria usually include: successful unit, integration, and acceptance tests; no critical vulnerabilities after scanning; a signed artifact and signature verification; an SBOM; a checksum or hash matching build info; and approval by the responsible person. For the test environment, some checks may be automated; production requires manual confirmation and an audit record.

There are usually three control points: automated checks when promoting to test, release engineer approval when issuing a release, and operations owner confirmation before production. Hotfixes add an emergency approval with a recorded reason.

**Scenarios.**

- **Hotfix.** Verify the build and promote it through emergency approval, then merge the change into the main branch. The fix is deployed and the approval and version are recorded.
- **Rollback.** Deploy the previous immutable version by hash without rebuilding and record the action. The service returns to a known version.
- **Failed test.** Stop the pipeline, notify the team, and do not promote the build. The defective artifact does not reach release and production remains unchanged.

Retirement does not mean deletion: the version is marked obsolete, its deployment rights are revoked, but the artifact and metadata are retained according to the retention policy. This allows incident investigation and confirms what actually ran in the past.

The lifecycle is tied to [retention policies](#retention-cleanup-and-quotas): old versions are deleted on schedule, but the latest releases and versions referenced by deployments are kept. [Traceability](#traceability-and-metadata) links the version, hash, build info, and deployment record. The data flow is described in [Jenkins and JFrog Artifactory Integration](#jenkins-and-jfrog-artifactory-integration).

## Storage Tools and Technologies

Tool choice depends on artifact types, isolation requirements, deployment model, and budget. This course uses JFrog Artifactory as the primary tool, so it is described in more detail; the other options are included for comparison and context.

### JFrog Artifactory

JFrog Artifactory is an artifact management platform. Depending on the edition, it supports Maven, Gradle, npm, NuGet, PyPI, RubyGems, Go, Helm, Docker, and generic files, with shared authorization, metadata, and search. Artifactory OSS, for example, focuses on Java packages; check the formats and features of the chosen license.

Repositories can be local, remote proxies, or virtual access points. [Federated repositories](https://docs.jfrog.com/artifactory/docs/federated-repositories) and [self-hosted high availability](https://docs.jfrog.com/installation/docs/high-availability) require Enterprise X or Enterprise+. Artifactory stores build info and supports promotion; Xray adds scanning with an appropriate license. [JFrog CLI](https://docs.jfrog.com/integrations/docs/jfrog-cli) and the REST API automate operations. [Permissions](https://docs.jfrog.com/administration/docs/permissions) apply to repositories and path patterns; builds and Release Bundles are separate resources. Quotas and [cleanup policies](https://docs.jfrog.com/administration/docs/cleanup-policies) are available subject to edition and version. Limitations include license cost, administration, and vendor lock-in. Documentation: <https://docs.jfrog.com/artifactory/docs/>.

### Nexus Repository

Sonatype Nexus Repository is an alternative artifact manager with local, proxy, and group repositories. Formats and features depend on the edition. Its [edition table](https://help.sonatype.com/en/nexus-repository-tiers-and-feature-availability.html) lists high availability for Pro, Pro+, and Enterprise; cloud blob stores and other features also depend on the license. Compare cost and complexity for the actual use case. Documentation: <https://help.sonatype.com/en/sonatype-nexus-repository.html>.

### GitHub Packages

GitHub Packages is a set of package registries built into GitHub. It supports npm, Maven, Gradle, NuGet, RubyGems, and containers, integrates closely with GitHub Actions, and inherits repository permissions. It is convenient for projects on GitHub but limited by the ecosystem, quotas, and simpler retention policies. Documentation: <https://docs.github.com/en/packages>.

### Harbor and Cloud Registries

**Harbor** is an open-source registry for container images and Helm charts, with projects, roles, quotas, replication, scanning, and signing integrations, but it does not replace a universal package manager. **Cloud registries** tie users to their provider: Amazon ECR and Azure Container Registry focus on containers and OCI artifacts, while Google Artifact Registry also supports Maven, npm, PyPI, Go, and other formats. Scanning and replication depend on the service and plan. Harbor documentation: <https://goharbor.io/docs/>.

The choice depends on formats, deployment model, license, and required capabilities. Selection criteria are summarized below.

### Comparison and Selection Criteria

For tool selection, it helps to put the key differences in one table. The criteria cover features and operational constraints: deployment model, cost, and vendor lock-in.

| Criterion | Artifactory | Nexus Repository | GitHub Packages | Harbor | Amazon ECR |
| --- | --- | --- | --- | --- | --- |
| Supported formats | Maven, npm, NuGet, PyPI, Docker, Helm, generic | Maven, npm, NuGet, PyPI, Docker, Helm, generic | npm, Maven, Gradle, NuGet, RubyGems, containers | Containers, Helm | Containers, OCI artifacts |
| Deployment model | Self-hosted and cloud | Self-hosted; cloud in commercial editions | GitHub cloud | Self-hosted | AWS cloud |
| High availability and replication | Self-hosted HA and federation: Enterprise X/+ | HA: Pro, Pro+, Enterprise; content replication requires a license | Managed by GitHub | Replication between instances | Cross-region replication |
| Access control | Repository and path permissions; separate build and Release Bundle permissions | Roles and repository permissions | Inherited GitHub permissions | Projects and roles | IAM policies |
| Retention and cleanup | Project quotas; cleanup depends on subscription and version | Cleanup policies in licensed editions | Quotas and package deletion | Quotas and retention policies | Lifecycle policies |
| Scanning and signing | Licensed Xray; external artifact signing, GPG for Release Bundles subject to license | Licensed Nexus IQ; external signing | Dependabot and CodeQL for source repositories; signing via GitHub Actions | Trivy; cosign/Notary | ECR scanning; external signing |
| Build info and traceability | Build info, properties, search | Limited component metadata | Links to Actions and commits | Image metadata and audit | Image metadata, CloudTrail |
| Cost and vendor lock-in | License; JFrog lock-in | Free edition; Pro license | Included in the GitHub plan, with quotas | Open source; operational cost | Pay-as-you-go; AWS lock-in |

JFrog Distribution signs [Release Bundle v1 with a GPG key](https://docs.jfrog.com/artifactory/docs/create-release-bundles-v1); its [distribution](https://docs.jfrog.com/artifactory/docs/distribute-release-bundles-v1) requires Enterprise+. This does not imply built-in signing of every individual artifact.

Amazon ECR is an example of a cloud registry and does not represent all features of Google Artifact Registry or Azure Container Registry. Check current plans, versions, and licenses before selecting a product.

**Small team on GitHub.** If code and pipelines already live in GitHub, GitHub Packages offers minimal overhead: permissions are inherited from the repository, and publishing runs from GitHub Actions. Limitations include storage and traffic quotas and less flexible policies. As format coverage or audit requirements grow, consider Artifactory or Nexus.

**Enterprise with self-hosting and compliance requirements.** Such organizations need data control, audit, access separation, and scanning. Artifactory fits a mixed artifact portfolio and complex promotion scenarios; Nexus fits a Maven-centric portfolio and a limited budget. In both cases, verify high availability, backup, and scanner integration (Xray or Nexus IQ).

**Cloud-native project with containers.** If the project lives in one cloud, a managed registry is simpler: Amazon ECR for AWS, Google Artifact Registry for Google Cloud, and Azure Container Registry for Azure. If multi-cloud portability or self-control is required, choose Harbor: it provides role-based access, scanning, signing, and replication, but does not replace a universal package manager.

## Storage Architecture and Resilience

Storage architecture determines how clients retrieve artifacts, where data physically resides, and what happens when a node or site fails. A typical design includes a virtual repository as the single entry point, local and remote repositories, shared binary storage, and a metadata database.

There are several repository types:

- **Local** repositories store a company’s own artifacts.
- **Remote (proxy)** repositories cache artifacts from an external source such as Maven Central, the npm registry, or Docker Hub.
- **Virtual** repositories aggregate multiple local and remote repositories under one address and select a source by package name.
- **Federated** repositories behave like local repositories but synchronize across multiple Artifactory sites.

It is important to distinguish remote and virtual repositories: the former stores a cache of downloaded files, while the latter does not store artifacts and only routes requests. A federated repository differs from both: it is a synchronized local repository. Virtual repositories simplify client configuration: the address stays stable when the repository composition changes. In Artifactory, a virtual repository can aggregate a local `libs-release-local` and a remote `maven-central`; in Nexus, a group repository plays the same role.

```mermaid
flowchart LR
    C[Client] --> V[Virtual repository]
    V -->|first-party artifacts| L[Local repository]
    V -->|external dependencies| R[Remote repository]
    R -->|cache hit| B[(Binary storage)]
    R -->|cache miss| E[External registry]
    E -->|download| R
    L --> B
```

**Proxying and caching.** A remote repository reduces load on the external source and speeds up builds but creates a dependency on source availability for the first request. If the external registry is unavailable, an artifact that is not in the cache cannot be retrieved; critical dependencies should be pre-warmed or stored in a local repository. The cache also needs cleanup, otherwise it consumes as much space as first-party artifacts. For external dependencies, configure a cache retention period and monitor cache misses.

**High availability.** A production deployment may use multiple nodes behind a load balancer, a shared metadata database, and a shared storage layer. If a node fails, the load balancer routes requests to healthy nodes; failure of shared storage can affect the whole cluster, so it needs separate protection. Self-hosted Artifactory HA requires Enterprise X or Enterprise+; Sonatype lists HA for Pro, Pro+, and Enterprise. Requirements depend on the version and deployment.

**Replication and disaster recovery.** Artifactory supports replication and federation depending on the license. Licensed Nexus editions offer [content replication](https://help.sonatype.com/en/content-replication.html); disaster recovery can also use storage and database replication and backups. The recovery point objective (RPO) describes acceptable data loss, and the recovery time objective (RTO) describes acceptable downtime. Replication is not a backup: some forms also replicate accidental deletion.

**Binary storage.** Storage options differ in scalability, resilience, and cost.

| Option | Pros | Limitations |
| --- | --- | --- |
| Local disk | Simple and low latency | Not suitable for multiple nodes; limited scalability |
| NFS | Shared access for multiple nodes | Single point of failure; locking and performance degradation |
| S3-compatible storage | Scalability, versioning, lifecycle | Network latency, traffic cost, provider dependency |

Artifactory can store binaries, for example, on local disk, NFS, or S3; support depends on configuration and license. Nexus uses blob stores, with cloud options available in commercial editions.

**Backup.** Back up consistently: the metadata database, binary storage, configuration, and encryption keys. Backing up only files or only the database yields an incomplete restore. Regularly test restoration and verify checksums; keep backups separate from the primary site. The [retention policy](#retention-cleanup-and-quotas) affects which versions remain available when a backup runs.

## Retention, Cleanup, and Quotas

Creating and storing artifacts eventually encounters storage capacity limits, availability requirements, and the need to manage the lifecycle of versions. Keeping every version is costly and inefficient, so teams use retention and cleanup policies. A retention policy defines how many and which artifact versions remain in storage, when they can be deleted, and who is responsible. It continues the artifact lifecycle and directly affects storage cost, build speed, and rollback capability.

A retention policy includes four elements:

- **scope** — repositories, package types, and paths the rule applies to;
- **trigger** — version age, version count, or package properties; for example, “older than 14 days” or “keep the last 10”;
- **protective exceptions** — release versions, the `latest` tag, versions referenced by active deployments, and legal holds;
- **action and process** — delete, move to archive, or quarantine; dry run, approval, and audit logging.

For example, delete snapshot versions older than 14 days while keeping the last 10, release candidates, and versions referenced by active deployments; run a dry run before deletion.

**Retention matrix.** Example distribution of artifacts by retention:

| Artifact type | Where stored | Retention | What is deleted | Exceptions |
| --- | --- | --- | --- | --- |
| Snapshot builds | Snapshot repository | At least 14 days and the last 10 builds | Older than 14 days, except the last 10 and exceptions | Release candidates and versions in active deployments |
| Release artifacts | Release repository | Indefinitely or until retirement | Only after approval and expiry | Versions in production, legal holds |
| Temporary reports, coverage, logs | Separate repository | 7–30 days | On expiry | Reports attached to an incident or release |
| External dependency cache | Remote repository | Per cache settings, e.g. 30–90 days | Least recently used objects | Critical dependencies pre-warmed before a build |

Artifactory package cleanup policies apply to local repositories, including [federated repositories](#storage-architecture-and-resilience). Remote caches use separate settings; virtual repositories do not store files themselves.

The values are examples, not a universal standard: for daily builds, keeping 10–20 recent versions is reasonable; for weekly builds, 5–10; releases are kept as long as support and audit require.

**Quotas.** A quota sets a limit on storage capacity or the number of artifacts. Its scope and enforcement depend on the product: it may block uploads or only warn when a threshold is reached. As the limit approaches, analyze usage and perform a dry run before cleanup. See the [JFrog](https://docs.jfrog.com/projects/docs/manage-storage-quotas) and [Sonatype](https://help.sonatype.com/en/blob-stores.html) documentation for details.

**Cleanup mechanisms.** Rules can account for repositories, package types, age, and version counts. The availability of rules, dry runs, and recovery depends on the product and version; see the [JFrog](https://docs.jfrog.com/administration/docs/cleanup-policies) and [Sonatype](https://help.sonatype.com/en/cleanup-policies.html) documentation for details. Delete artifacts through the manager, not directly from the filesystem, to avoid inconsistent metadata and binaries.

**Risks.** Deleting an artifact referenced by an active deployment can break rollback. Check build info, hashes, and deployment records before deletion. Artifactory package cleanup does not check membership in a build or Release Bundle. Cleanup of packages, builds, and Release Bundles v2 permanently deletes associated evidence; the trash can does not guarantee its recovery. Preserve needed evidence separately and test backups. Cleaning an external dependency cache can also prevent a build from downloading dependencies.

**Audit.** Record who deleted an artifact, when, under which policy, and what was deleted. Configure cleanup and quota notifications and retain dry-run results with the audit log. After retirement, a version may be archived or held until deletion is permitted; this is not Xray quarantine.

## Artifact Security and Scanning

Supply-chain security matters throughout the artifact's journey, from build and publication to deployment. The repository must be protected against substitution, while the artifact and its dependencies must also be checked for known vulnerabilities and leaked secrets. These measures complement one another: access control reduces the risk of unauthorized publication, while checks help identify problems in the published content.

General secure-development principles, secret handling, and CI/CD protection are covered in [Chapter 11](11_security.en.md); industry guidance is provided by [NIST SP 800-218 (SSDF)](https://csrc.nist.gov/pubs/sp/800/218/final) and the [OWASP DevSecOps Guideline](https://github.com/OWASP/DevSecOpsGuideline). The table summarizes key threats to artifacts and the corresponding controls.

| Threat | Control | Where applied |
| --- | --- | --- |
| Artifact substitution | Checksum, hash, signature, and signature verification | At publication and before deployment |
| Unauthorized access | Role-based access control, anonymous access disabled, tokens | Repository and CI/CD |
| Secret leakage | Secrets in a secret store; artifact secret scanning | Build and publication |
| Vulnerable dependency | Xray, Trivy, Nexus IQ; block on critical vulnerabilities | On upload, on schedule, before promotion |
| Malicious package | Source and signature verification, allowlist, scanning | External and proxy repositories |
| Missing audit | Access and operation logs, immutable log storage | Repository and CI/CD |
| CI account compromise | Short-lived tokens, least privilege, rotation | CI/CD |

Access to the repository follows least privilege: each participant receives only the permissions needed for their work. Publishing to a snapshot repository, promoting to a release repository, and deleting require different permissions. In Artifactory, permissions can be restricted to a repository and path pattern; separate developer, release engineer, and operations roles help divide responsibility. Automation uses service accounts without administrator rights and scoped, short-lived tokens that are rotated regularly. Anonymous access is disabled where it is not needed.

Access control reduces the risk of substitution but does not replace content verification. TLS protects transfers, while integrity is checked against a hash obtained from a trusted source. For containers, an image digest identifies the exact content, whereas a tag can change. A release repository is configured so that a published artifact cannot be overwritten: changes require a new version.

A signature complements integrity verification with information about the signer. For example, [cosign/Sigstore](https://docs.sigstore.dev/) can be used to sign artifacts. For this control to work, both the signature and trust in the signer must be verified before deployment; for containers, verification can also be built into an admission controller.

Even an unchanged, signed artifact can contain vulnerable components. Scanning is therefore performed on upload and before promotion, and repeated on a schedule as new vulnerabilities become known after publication. A policy can block promotion based on the result. Xray integrates with Artifactory, Trivy supports containers and SBOMs, and Nexus IQ checks components and licenses. When an exception is needed, document its owner and expiry rather than disabling the scanner.

An inventory of software components helps identify affected versions. An SBOM (software bill of materials) is a machine-readable list of components and dependencies that can include versions and licenses. Store an SBOM in CycloneDX or SPDX format next to the artifact and link it to build info. This helps identify versions containing a newly vulnerable component and check component licenses.

Artifacts also need a separate check for accidentally included secrets such as passwords, keys, and tokens. If a secret is found, revoke it and rebuild the artifact without it.

When a problem is discovered, tamper-resistant logs of publication, promotion, deletion, and permission changes support the investigation. Together with build info, the hash, and deployment records, they can show which version is affected, which commit produced it, who promoted it, and where it is used. This [traceability](#traceability-and-metadata) helps identify affected systems and revoke a specific version.

## Traceability and Metadata

Traceability answers: which commit produced the artifact, who built it and when, what exactly was verified, who promoted the version, and where it runs. Without it, finding affected systems during an incident and proving that production runs a verified artifact is impossible.

**Traceability chain.** The minimum chain is: commit SHA → CI run ID → build info → artifact and hash → promotion record → deployment record.

```mermaid
flowchart LR
    C[Commit SHA] --> R[CI run ID]
    R --> B[Build info]
    B --> A[Artifact and hash]
    A --> P[Promotion record]
    P --> D[Deployment record]
```

Each link must be immutable and unambiguous. The commit SHA pins the source state, the run ID pins a specific build, build info records composition and parameters, and the hash pins exact artifact content. The promotion record shows who moved the version to the next repository or environment and when; the deployment record shows where the version runs.

**Build info composition.** Typically record build name and number, CI URL or run ID, VCS revision (commit SHA), modules and dependencies, environment variables, the user or service account, and start/end times. Environment variables may contain secrets, so only safe values go into build info and secrets are masked.

**Artifact metadata.** The table uses logical names for search and cross-system links. Availability and mapping to fields or properties depend on the integration; custom properties must be configured.

| Property | Purpose | Example | Where stored |
| --- | --- | --- | --- |
| `build.name` | Build name | `myapp` | Build info field; artifact properties depend on integration |
| `build.number` | Build number | `42` | Build info field; artifact properties depend on integration |
| `vcs.revision` | Source commit | `9f2c...` | VCS revision in build info when collected |
| `ci.run.id` | Run identifier | `jenkins-1842` | Custom mapping to CI |
| `artifact.sha256` | Content hash | `a1b2...` | Checksum or custom property |
| `deploy.environment` | Deployment environment | `prod` | Custom deployment record |
| `promotion.target` | Promotion target | `libs-release-local` | Custom mapping to promotion history |
| `sbom.reference` | SBOM reference | `sbom/myapp-42.cdx.json` | Custom property or external link |

Properties allow filtering artifacts by build, commit, environment, and hash. Before deleting a version, for example, find all artifacts with `deploy.environment=prod` and confirm they are not in use. In Artifactory, properties and AQL are convenient for this; build info can be retrieved via the REST API.

In this example, `TOKEN` is a previously obtained least-privilege token, `artifactory.example.com` is a placeholder, and `myapp` and `42` are an example build name and number. Do not print the token in logs; process arguments may be visible to other users.

```bash
curl -fsS -H "Authorization: Bearer $TOKEN" \
  "https://artifactory.example.com/artifactory/api/build/myapp/42"
```

The request returns available build info; its fields depend on what the pipeline collected and published.

**Promotion history.** Records of who moved a version, when, and between which repositories should be protected against modification. Investigations also need CI/CD and deployment logs linked to build info via the run ID.

**Provenance and SLSA.** Provenance describes how exactly an artifact was produced: from which source code, by which build process, with which dependencies, and with what signature. [SLSA](https://slsa.dev/) defines assurance levels for that description. Provenance complements build info rather than replacing it: build info answers “what was built and with which parameters,” while provenance answers “how and by whom it is attested.”

Traceability is tied to [artifact promotion](#artifact-lifecycle-and-promotion) and [security](#artifact-security-and-scanning). After an artifact is deleted, its properties and links may be impossible to restore unless they are preserved in backups or external systems. The [retention policy](#retention-cleanup-and-quotas) must therefore account for both artifacts and their associated metadata.

## Artifact Storage Best Practices

These practices consolidate the requirements from previous sections into a working checklist and draw on the Continuous Delivery approach (Humble, Farley) and The DevOps Handbook (Kim et al.). They can be used as a team reference and as a basis for pipeline reviews.

1. **Build the artifact once and pass it between stages.**
   - Why: the same content is tested and deployed, not a new build.
   - How to verify: the pipeline has one build stage, the artifact hash matches in test and production, and the promotion history records an owner.
   - Learn more: [lifecycle](#artifact-lifecycle-and-promotion).

2. **Store artifacts outside Jenkins.**
   - Why: the agent workspace is temporary, and Jenkins is not an artifact system of record.
   - How to verify: no release artifact exists only in a workspace; Jenkins keeps only short-lived files.
   - Learn more: [introduction](#introduction-to-artifact-storage).

3. **Separate snapshot and release repositories.**
   - Why: snapshot builds may be overwritten; release builds must not.
   - How to verify: the release repository has no `-SNAPSHOT` versions, and policy forbids overwriting.
   - Learn more: [versioning](#artifact-versioning).

4. **Use immutable identifiers.**
   - Why: a tag can be reassigned; a hash points to exactly one content.
   - How to verify: production does not use `latest`; deployment uses a hash or protected tag.
   - Learn more: [versioning](#artifact-versioning).

5. **Configure retention and quotas.**
   - Why: without cleanup, cost, backup time, and the risk of running out of space grow.
   - How to verify: retention periods and version counts are set, with dry runs, quotas, and exceptions for versions in use.
   - Learn more: [retention policies](#retention-cleanup-and-quotas).

6. **Protect access and integrity.**
   - Why: substitution or unauthorized publication invalidates every check.
   - How to verify: anonymous access is disabled, permissions follow least privilege, TLS is enabled, and release repositories are immutable.
   - Learn more: [security](#artifact-security-and-scanning).

7. **Scan and sign artifacts.**
   - Why: vulnerabilities and malicious packages must be blocked before production, and signatures prove authorship.
   - How to verify: scanning runs on upload, on schedule, and before promotion; signatures are verified before deployment.
   - Learn more: [security](#artifact-security-and-scanning).

8. **Keep SBOMs and build info next to the artifact.**
   - Why: a new vulnerability requires quickly finding affected versions and components.
   - How to verify: every release has a CycloneDX or SPDX SBOM and linked build info.
   - Learn more: [security](#artifact-security-and-scanning).

9. **Link the artifact to its commit and deployment.**
    - Why: you must be able to answer what exactly runs in production and where it came from.
    - How to verify: the hash leads to the commit, CI run, promotion record, and deployment record.
    - Learn more: [traceability](#traceability-and-metadata).

10. **Ensure resilience and backup.**
    - Why: losing the repository stops builds and deployments.
    - How to verify: replication or a secondary site is configured; metadata, binary objects, configuration, and keys are backed up; restoration is tested.
    - Learn more: [storage architecture](#storage-architecture-and-resilience).

11. **Automate and document the rules.**
    - Why: manual checks are forgotten, and rules must apply equally to everyone.
    - How to verify: policies are defined as code or configuration, checks are embedded in the pipeline, and an incident runbook exists.
    - Learn more: [retention policies](#retention-cleanup-and-quotas).

**Anti-patterns.** Common mistakes and their consequences:

- **Keeping artifacts only in the Jenkins workspace.** Agent cleanup or node loss destroys the build output.
- **Rebuilding the project at every stage.** Production receives an artifact that was never tested.
- **Using `latest` or mutable tags in production.** It is unclear which version runs, and rollback becomes ambiguous.
- **Keeping everything forever with no cleanup.** Costs grow, backups slow down, and search becomes less convenient.
- **Not verifying checksums and signatures.** Artifact substitution goes unnoticed.
- **Copying artifacts between environments manually.** There is no audit trail, and the wrong version is easily promoted.
- **Storing secrets in artifacts or plain-text pipeline variables.** The secret enters history and requires urgent rotation.
- **Disabling the scanner to make the pipeline pass.** A vulnerable or malicious package reaches production.

**Implementation checklist:**

- [ ] The artifact is built once and passed between stages.
- [ ] Artifacts are stored outside Jenkins.
- [ ] Snapshot and release repositories are separated.
- [ ] The release repository is immutable.
- [ ] Production does not use `latest`.
- [ ] Promotion goes through approval gates.
- [ ] Retention, cleanup, and quota policies are configured.
- [ ] Deletion excludes versions from active deployments.
- [ ] Anonymous access is disabled; roles and tokens are used.
- [ ] TLS and integrity verification are enabled.
- [ ] Scanning runs on upload, on schedule, and before promotion.
- [ ] Artifacts are signed, and signatures are verified before deployment.
- [ ] SBOMs and build info are stored next to the artifact.
- [ ] Traceability extends to the commit and deployment record.
- [ ] Backup and restoration have been tested.

## Jenkins and JFrog Artifactory Integration

Integration connects the stages: build → publish the artifact → publish build info → promote the verified version → deploy. Jenkins connects to Artifactory by URL and publishes files; build info associates them with the run and collected metadata.

There are several integration options. The Artifactory Plugin for Jenkins provides `rtUpload`, `rtPublishBuildInfo`, and `rtPromote`; `rtBuildInfo` with `captureEnv` enables environment data collection. The separate JFrog Plugin runs JFrog CLI operations such as `jf rt upload`, `jf rt build-publish`, and `jf rt build-promote`. The REST API supports implementing the same classes of operations directly, but the client must manage metadata and errors. The plugins have different, non-interchangeable steps.

Store credentials in Jenkins Credentials and use short-lived, scoped tokens for automation. Do not put passwords or tokens in a Jenkinsfile or logs. Before promotion, verify tests, artifact identity, and required approvals; collect environment data only when necessary and without secrets. Detailed setup and pipeline examples are outside this chapter.

## Bibliography

### Official Documentation

1. JFROG. Artifactory Documentation [online]. Available at: <https://docs.jfrog.com/artifactory/docs/>. Accessed: 29.11.2026.
2. JFROG. JFrog CLI [online]. Available at: <https://docs.jfrog.com/integrations/docs/jfrog-cli>. Accessed: 29.11.2026.
3. SONATYPE. Nexus Repository Documentation [online]. Available at: <https://help.sonatype.com/en/sonatype-nexus-repository.html>. Accessed: 29.11.2026.
4. GITHUB. GitHub Packages Documentation [online]. Available at: <https://docs.github.com/en/packages>. Accessed: 29.11.2026.
5. HARBOR. Harbor Documentation [online]. Available at: <https://goharbor.io/docs/>. Accessed: 29.11.2026.
6. CNCF DISTRIBUTION. Distribution Registry HTTP API V2 [online]. Available at: <https://distribution.github.io/distribution/spec/api/>. Accessed: 29.11.2026.
7. SIGSTORE. Sigstore Documentation [online]. Available at: <https://docs.sigstore.dev/>. Accessed: 29.11.2026.
8. SLSA. Supply-chain Levels for Software Artifacts [online]. Available at: <https://slsa.dev/>. Accessed: 29.11.2026.
9. JFROG. Permissions [online]. Available at: <https://docs.jfrog.com/administration/docs/permissions>. Accessed: 29.11.2026.
10. JFROG. Manage Storage Quotas [online]. Available at: <https://docs.jfrog.com/projects/docs/manage-storage-quotas>. Accessed: 29.11.2026.
11. SONATYPE. Blob Stores [online]. Available at: <https://help.sonatype.com/en/blob-stores.html>. Accessed: 29.11.2026.
12. APACHE MAVEN. Maven Release Plugin: Usage [online]. Available at: <https://maven.apache.org/maven-release/maven-release-plugin/usage.html>. Accessed: 29.11.2026.
13. JFROG. Federated Repositories [online]. Available at: <https://docs.jfrog.com/artifactory/docs/federated-repositories>. Accessed: 29.11.2026.
14. JFROG. High Availability [online]. Available at: <https://docs.jfrog.com/installation/docs/high-availability>. Accessed: 29.11.2026.
15. JFROG. Cleanup Policies [online]. Available at: <https://docs.jfrog.com/administration/docs/cleanup-policies>. Accessed: 29.11.2026.
16. SONATYPE. Nexus Repository Editions and Feature Availability [online]. Available at: <https://help.sonatype.com/en/nexus-repository-tiers-and-feature-availability.html>. Accessed: 29.11.2026.
17. SONATYPE. Content Replication [online]. Available at: <https://help.sonatype.com/en/content-replication.html>. Accessed: 29.11.2026.
18. SONATYPE. Cleanup Policies [online]. Available at: <https://help.sonatype.com/en/cleanup-policies.html>. Accessed: 29.11.2026.
19. JFROG. Create Release Bundles v1 [online]. Available at: <https://docs.jfrog.com/artifactory/docs/create-release-bundles-v1>. Accessed: 29.11.2026.
20. JFROG. Distribute Release Bundles v1 [online]. Available at: <https://docs.jfrog.com/artifactory/docs/distribute-release-bundles-v1>. Accessed: 29.11.2026.

### Books

1. HUMBLE, J.; FARLEY, D. Continuous Delivery: Reliable Software Releases through Build, Test, and Deployment Automation. 2010. Addison-Wesley Professional.
2. KIM, G.; HUMBLE, J.; DEBOIS, P.; WILLIS, J. The DevOps Handbook: How to Create World-Class Agility, Reliability, and Security in Technology Organizations. 2016. IT Revolution Press.

### Standards and Articles

1. NIST. SP 800-218: Secure Software Development Framework (SSDF) Version 1.1. 2022 [online]. Available at: <https://csrc.nist.gov/pubs/sp/800/218/final>. Accessed: 29.11.2026.
2. OWASP. DevSecOps Guideline [online]. Available at: <https://github.com/OWASP/DevSecOpsGuideline>. Accessed: 29.11.2026.

## Glossary

- **Artifact** — the result of an automation task that is stored and used by other tasks or people. In CI/CD it can be a binary, an archive, a container image, a test report, or documentation.
- **Artifact Manager** — a product that combines repositories and adds permissions, metadata, retention policies, and promotion. Examples include JFrog Artifactory and Sonatype Nexus Repository.
- **Build Artifact** — an artifact produced by building the project: a JAR or WAR file, a binary, a package, or a container image. This is what passes checks and reaches production.
- **Build Info** — metadata about a build: name and number, CI run, VCS revision, modules, dependencies, user, and time. It links the artifact to source code and the pipeline.
- **Checksum and Hash** — values computed from artifact content to verify integrity. A container image digest uniquely identifies content.
- **Federated Repository** — a repository that behaves like a local one but synchronizes its contents across multiple Artifactory sites. It is used by distributed teams as a single source of truth.
- **Immutable Artifact** — an artifact whose content cannot be overwritten after publication. Deployment uses a hash or a tag protected by an immutability policy.
- **Local Repository** — a repository for a company’s own artifacts. Unlike a remote repository, it does not proxy an external source.
- **Package** — an artifact formatted according to an ecosystem’s rules and containing metadata: name, version, dependencies, and checksum. It is installed by a package manager.
- **Promotion** — moving or copying a verified artifact between environments and repositories without rebuilding. It is accompanied by approval gates and a history record.
- **Provenance** — a description of how an artifact was produced: from which source code, by which build process, with which dependencies, and with what signature. It complements build info but does not replace it.
- **Registry** — a service for storing and cataloging artifacts of one standardized type. It implements an ecosystem protocol such as Docker Registry or npm Registry.
- **Release and Snapshot** — a snapshot build may be overwritten and is used for work in progress; a release pins an immutable version for production.
- **Remote (Proxy) Repository** — a repository that caches artifacts from an external source and serves them to clients. On a cache miss it depends on source availability.
- **Repository** — a universal store for artifacts of different types and formats. It does not replace version control: source code lives in Git.
- **Retention Policy and Quota** — a policy defines version retention and deletion; a quota sets a size threshold for a project or storage. Depending on the product, it limits uploads or only warns.
- **SBOM** — a machine-readable list of software components and dependencies. It can be stored next to the artifact in CycloneDX or SPDX format.
- **Virtual Repository** — a single access point that aggregates multiple local and remote repositories and routes requests by package name. It does not store artifacts itself.

See also: Jenkins archiving (`archiveArtifacts`) — [Chapter 06](06_jenkins.en.md); security and secrets — [Chapter 11](11_security.en.md); immutable artifacts — [Chapter 12](12_best_practices.en.md#immutable-artifacts).
