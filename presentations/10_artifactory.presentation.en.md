# Artifact Storage and JFrog Artifactory

## Slide 1. Artifact Storage and JFrog Artifactory

```slide:title
+----------------------------------------------------------------+
|                                                                |
|                                                                |
|                                                                |
|                                                                |
|           =Artifact Storage and JFrog Artifactory              |
|                                                                |
|                                                                |
|                                                                |
+----------------------------------------------------------------+
|                                                                |
|                                          >>Mihail Croitor, MSU |
|                               >>Automation and Scripting, 2026 |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Welcome. This presentation is about managing the outputs of software delivery: packages, binaries, container images, and the metadata that identifies them. We will focus on the practices that make those outputs reproducible, secure, and ready to move through a CI/CD pipeline, with JFrog Artifactory as the main example.

## Slide 2. Section: Core Concepts & Terminology

```slide:section
+----------------------------------------------------------------+
|                                                                |
|   +--------------------------------------------------------+   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   |             =Core Concepts & Terminology               |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   +--------------------------------------------------------+   |
|   |        >>Build once. Identify clearly. Store safely.   |   |
|   +--------------------------------------------------------+   |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ We start with the foundations: why dedicated artifact storage is essential for CI/CD, and the exact definitions of terms you will encounter in real engineering teams—artifact, build artifact, package, registry, repository, and artifact manager.

## Slide 3. Why Artifact Storage Matters

```slide:content
+----------------------------------------------------------------+
| "Build once, deploy many"                                      |
|                                                                |
+----------------------------------------------------------------+
| Problem with rebuilding at every stage                         |
| - Compiler, dependency, or time differences break identity     |
| - Tested binary != deployed binary, even on the same commit    |
|                                                                |
| Dedicated storage vs. CI workspace                             |
| - Jenkins agents are temporary; keep only short-lived files    |
| - Repository provides shared catalog, policies, and metadata   |
| - Enables reproducibility, security checks, and space control  |
|                                                                |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ A modern CI/CD pipeline has stages: build, test, scan, publish, and deploy. If you rebuild at each stage, the artifact you deploy is no longer the exact one you tested—even from the same Git commit—because dependencies, tool versions, or timestamps can differ. Mature CI/CD follows "build once, deploy many": create the artifact once and pass it unchanged across stages. Keep temporary files on Jenkins agents, and store release artifacts in a dedicated repository.

## Slide 4. Key Terminology: Artifacts & Packages

```slide:content
+----------------------------------------------------------------+
| Fundamental Terms                                              |
|                                                                |
+----------------------------------------------------------------+
| Artifact                                                       |
| - Any automation output stored for other tasks or people       |
| Build Artifact                                                 |
| - Compiled output that passes checks and reaches production    |
|   (JAR, WAR, binary, container image, language package)        |
| Package                                                        |
| - Artifact formatted per ecosystem rules with metadata         |
|   (name, version, dependencies, checksum) for package managers |
| Delivery Evidence                                              |
| - SBOMs, test reports, coverage, signatures, and docs          |
+----------------------------------------------------------------+
```

__Comment:__ Let us agree on precise terminology. An "artifact" is any output of an automation task stored for reuse—an executable, archive, image, test report, or documentation. A "build artifact" is specifically what is produced by building the project and moves through checks to production. A "package" follows ecosystem conventions (like npm, Maven, PyPI, or NuGet) and includes structured metadata such as name, version, dependencies, and checksums so a package manager can install it.

## Slide 5. Registry vs. Repository vs. Manager

```slide:two-columns
+----------------------------------------------------------------+
| Distinguishing Storage Roles                                   |
|                                                                |
+-----------------------------+----------------------------------+
| Registry                    | Repository & Manager             |
|                             |                                  |
| - One standardized type     | - Universal multi-format store   |
| - Strict ecosystem API      | - Holds binaries, archives, docs |
|   (npm, PyPI, Docker API)   | - Does NOT replace Git for code  |
| - E.g. Docker Registry,     | - Artifact Manager adds RBAC,    |
|   Harbor, npm Registry      |   metadata, retention, promotion |
|                             | - E.g. Artifactory, Nexus        |
| Analogy: specialized garage | Analogy: universal warehouse     |
|                             |                                  |
+-----------------------------+----------------------------------+
```

__Comment:__ Students often confuse registries and repositories. A registry stores one standardized artifact type and implements that ecosystem's strict protocol (for example, Docker Registry or PyPI). A repository is a universal store for diverse formats, though it never replaces Git for source code. An artifact manager like JFrog Artifactory or Sonatype Nexus combines multiple repositories and adds access control, metadata, retention, and promotion. Think of a registry as a specialized garage and an artifact manager as a universal warehouse.

## Slide 6. Artifact Versioning & Identity

```slide:two-columns
+----------------------------------------------------------------+
| Human-Readable Versions vs. Immutable Identity                 |
|                                                                |
+-----------------------------+----------------------------------+
| Complementary Strategies    | Mutable vs. Immutable            |
|                             |                                  |
| - SemVer: MAJOR.MINOR.PATCH | - Tags are mutable labels        |
| - CI build number (job+ID)  | - `latest` changes every push:   |
| - Timestamp: 20261128.42    |   unsafe for production deploys  |
| - Git tag + commit SHA      | - `-SNAPSHOT` allows overwrites  |
| - Image digest (sha256:...) | - Deploy by digest or protected  |
|                             |   immutable release tag          |
| Generate versions in CI     |                                  |
|                             |                                  |
+-----------------------------+----------------------------------+
```

__Comment:__ Versioning lets us state exactly what was built, tested, and deployed. Teams combine strategies: SemVer expresses compatibility, build numbers identify a CI run, commit SHAs link to source code, and image digests (`sha256:...`) pin exact bytes. Always distinguish mutable from immutable identifiers. A tag like `latest` or `1.4.2` can be overwritten unless protected by policy; `-SNAPSHOT` builds are meant to be overwritten during development. Production deployments must reference an immutable digest or protected release.

## Slide 7. Section: Lifecycle & Promotion

```slide:section
+----------------------------------------------------------------+
|                                                                |
|   +--------------------------------------------------------+   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                =Lifecycle & Promotion                  |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   +--------------------------------------------------------+   |
|   |          >>Same artifact from build to retirement.     |   |
|   +--------------------------------------------------------+   |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Now that we have the terminology and versioning model, let us trace how an artifact moves from initial build through testing, promotion, release, deployment, and eventual retirement.

## Slide 8. Lifecycle: Promote, Never Rebuild

```slide:content
+----------------------------------------------------------------+
| Artifact Lifecycle Stages                                      |
|                                                                |
+----------------------------------------------------------------+
| 1. Build & Publish -> create artifact, record build info       |
| 2. Test & Qualify  -> verify function, security, acceptance    |
| 3. Promote         -> move verified artifact without rebuild   |
| 4. Release & Deploy-> pin immutable version for production     |
| 5. Retire          -> mark obsolete, revoke deploy rights      |
|                                                                |
| Snapshot vs. Release Repositories                              |
| - Snapshot: work in progress, overwritable (`-SNAPSHOT`)       |
| - Release: immutable; fixes require publishing a new version   |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ The artifact lifecycle is: build, test, qualification, promotion, release, deployment, and retirement. The key rule is that promotion moves or copies the already-verified artifact between repositories—never rebuild it. Snapshot builds go into an overwritable snapshot repository. Once promoted to a release repository, the artifact must be immutable so that any version or hash always resolves to the exact bytes that passed verification.

## Slide 9. Promotion Gates & Scenarios

```slide:two-columns
+----------------------------------------------------------------+
| Control Points & Operational Scenarios                         |
|                                                                |
+-----------------------------+----------------------------------+
| Approval Gates (Dev->Prod)  | Real-World Scenarios             |
|                             |                                  |
| - Tests & scan pass (0 crit)| - Hotfix: emergency approval +   |
| - Hash, signature, SBOM ok  |   recorded reason, merge back    |
| - Separation of duties:     | - Rollback: redeploy prior hash  |
|   Dev -> Snapshot           |   without rebuilding             |
|   Release Eng -> Test/Rel   | - Failed test: stop pipeline,    |
|   Ops Owner -> Production   |   never promote defective build  |
| - Direct prod push blocked  | - Retire: mark obsolete, keep    |
|                             |   metadata for audit/incidents   |
+-----------------------------+----------------------------------+
```

__Comment:__ Promotion acts as a technical and organizational control point. Automated checks verify test results, vulnerability scans, hashes, signatures, and SBOMs. Separation of duties ensures developers cannot push directly to production: release engineers approve releases and operations owners approve production. In practice, hotfixes use an audited emergency approval, rollbacks redeploy a known immutable hash, failed tests halt promotion, and retirement revokes deployment rights while keeping evidence for investigations.

## Slide 10. Section: Tools & Architecture

```slide:section
+----------------------------------------------------------------+
|                                                                |
|   +--------------------------------------------------------+   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                 =Tools & Architecture                  |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   +--------------------------------------------------------+   |
|   |       >>Choosing platforms and designing resilience.   |   |
|   +--------------------------------------------------------+   |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Next, we examine how artifact managers structure repositories internally, how to select the right platform for your team's constraints, and how to design storage for high availability and disaster recovery.

## Slide 11. Repository Types: Four Core Roles

```slide:content
+----------------------------------------------------------------+
| How Repositories Route & Store Artifacts                       |
|                                                                |
+----------------------------------------------------------------+
| Local                                                          |
| - Stores first-party artifacts built by the organization       |
| Remote (Proxy)                                                 |
| - Caches external registries (Maven Central, npm, Docker Hub)  |
| - Speeds builds; cache miss still needs upstream availability  |
| Virtual (Group in Nexus)                                       |
| - Single stable URL routing across local + remote repos        |
| - Stores no files itself; simplifies client configuration      |
| Federated                                                      |
| - Synchronizes local repository content across multiple sites  |
+----------------------------------------------------------------+
```

__Comment:__ Artifact managers organize storage into four roles. Local repositories store your own builds. Remote repositories proxy external sources and cache downloaded dependencies—pre-warming critical dependencies avoids build failures if upstream is down. Virtual repositories (called group repositories in Nexus) do not store files; they expose one stable endpoint that routes across local and remote repositories. Federated repositories synchronize local content across distributed Artifactory sites.

## Slide 12. Choosing an Artifact Platform

```slide:two-columns
+----------------------------------------------------------------+
| Matching Formats, Operations, and Budget                       |
|                                                                |
+-----------------------------+----------------------------------+
| Universal Managers          | Ecosystem & Cloud Registries     |
|                             |                                  |
| - JFrog Artifactory:        | - GitHub Packages:               |
|   broad formats, build info |   fits GitHub teams, has quotas  |
|   HA/federation/Xray = paid | - Harbor:                        |
| - Sonatype Nexus:           |   OSS containers/Helm + Trivy    |
|   Maven-strong, OSS tier    | - Cloud (ECR, GAR, ACR):         |
|   HA/cleanup need Pro+      |   managed, IAM, provider lock-in |
|                             |                                  |
| Check license & admin cost  | Pick simplest fit for formats    |
+-----------------------------+----------------------------------+
```

__Comment:__ Platform selection depends on supported formats, deployment model, compliance, and budget. Artifactory and Nexus support mixed ecosystems, though enterprise features like HA, replication, cleanup, and scanning depend on commercial editions. Small teams on GitHub can start with GitHub Packages. Container-only workloads fit Harbor (open-source, self-hosted with Trivy and cosign) or managed cloud registries like AWS ECR, Google Artifact Registry, and Azure Container Registry.

## Slide 13. Storage Architecture & Resilience

```slide:content
+----------------------------------------------------------------+
| High Availability, Binary Storage & Backups                    |
|                                                                |
+----------------------------------------------------------------+
| Production Topology                                            |
| - Multiple app nodes behind load balancer + shared metadata DB |
| - Shared binary storage: Local disk vs. NFS vs. S3-compatible  |
|                                                                |
| Backup & Disaster Recovery                                     |
| - Back up DB, binaries, config, and encryption keys together   |
| - Replication is NOT a backup (copies accidental deletions)    |
| - Define RPO (data loss) & RTO (downtime); test restoration    |
|                                                                |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Production deployments place multiple nodes behind a load balancer backed by a shared metadata database and shared binary storage. Local disk does not scale across nodes, NFS can become a bottleneck or single point of failure, and S3-compatible storage offers scalability at the cost of network latency. Always back up metadata, binaries, config, and encryption keys consistently—backing up only one yields a broken restore. Remember that replication can propagate accidental deletions, so test backups regularly against RPO and RTO targets.

## Slide 14. Retention, Cleanup, and Quotas

```slide:content
+----------------------------------------------------------------+
| Managing Storage Growth Safely                                 |
|                                                                |
+----------------------------------------------------------------+
| Four Elements of a Retention Policy                            |
| - Scope: repos, formats, paths | Trigger: age or version count |
| - Exceptions: releases, active deploys, legal/incident holds   |
| - Action & Process: dry run, approval, audit log, quota alerts |
|                                                                |
| Operational Rules                                              |
| - Example: drop snapshots >14d, keep last 10 & active deploys  |
| - Always delete via the manager, NEVER directly from disk      |
| - Verify build info/deployments before deleting (save rollback)|
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Keeping every snapshot forever drives up cost and slows backups. A retention policy defines scope, triggers (such as age >14 days or keeping the last 10 builds), protective exceptions (releases, active deployments, legal holds), and safe execution via dry runs and audit logs. Quotas warn or block uploads when limits approach. Always delete through the repository manager—deleting files directly from disk corrupts metadata—and verify no active deployment depends on a version before removing it.

## Slide 15. Section: Security, Traceability & Practice

```slide:section
+----------------------------------------------------------------+
|                                                                |
|   +--------------------------------------------------------+   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   |           =Security, Traceability & Practice           |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   +--------------------------------------------------------+   |
|   |        >>Trust, verify, and trace every release.       |   |
|   +--------------------------------------------------------+   |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ In the final section, we cover how to secure the artifact supply chain, maintain end-to-end traceability from commit to production, integrate Jenkins with Artifactory, and avoid common anti-patterns.

## Slide 16. Supply-Chain Security & Scanning

```slide:content
+----------------------------------------------------------------+
| Protecting Integrity and Content                               |
|                                                                |
+----------------------------------------------------------------+
| Access & Integrity                                             |
| - Least privilege RBAC, no anonymous access, short-lived tokens|
| - TLS in transit; immutable release repos; cosign/Sigstore     |
|                                                                |
| Scanning & Inventory                                           |
| - Scan on upload, before promotion, and on schedule            |
|   (JFrog Xray, Trivy, Nexus IQ) -> block critical CVEs         |
| - Store CycloneDX/SPDX SBOM; run separate secret scanning      |
| - Keep tamper-resistant logs of publish, promote, and delete   |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Supply-chain security requires layered controls. Enforce least-privilege RBAC, disable anonymous access, and use scoped, short-lived tokens for CI/CD. Protect integrity with TLS, immutable release repositories, hashes, and cryptographic signatures (such as cosign/Sigstore) verified before deployment. Scan artifacts on upload, before promotion, and on a schedule so newly disclosed CVEs are caught. Store an SBOM in CycloneDX or SPDX format alongside the artifact, scan for leaked secrets, and retain tamper-resistant audit logs.

## Slide 17. Traceability, Build Info & Provenance

```slide:content
+----------------------------------------------------------------+
| Answering "What Runs in Production and Where Did It Come From?"|
|                                                                |
+----------------------------------------------------------------+
| Minimum Traceability Chain                                     |
| - Commit SHA -> CI run ID -> Build info -> Artifact & hash     |
|   -> Promotion record -> Deployment record                     |
|                                                                |
| Metadata & Attestation                                         |
| - Build info: modules, dependencies, VCS rev, safe env vars    |
| - Properties (`vcs.revision`, `deploy.environment`, `sbom`)    |
| - Provenance (SLSA): attests how & by whom it was built        |
|                                                                |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ During an incident, you must trace a running service back to its exact source commit, CI run, dependencies, and approver. The traceability chain links commit SHA, CI run ID, build info, artifact hash, promotion record, and deployment record. Build info captures modules, dependencies, timestamps, and non-secret parameters; searchable properties link builds to environments and SBOMs. Provenance frameworks like SLSA add cryptographic attestation of how and by whom the artifact was produced.

## Slide 18. Jenkins and JFrog Artifactory

```slide:content
+----------------------------------------------------------------+
| Automating Publish, Build Info, and Promotion                  |
|                                                                |
+----------------------------------------------------------------+
| Pipeline Flow                                                  |
| - Build -> Upload to dev -> Publish build info -> Checks/gates |
|   -> Promote to release -> Deploy immutable version            |
|                                                                |
| Integration Options (non-interchangeable steps)                |
| - Artifactory Plugin: `rtUpload`, `rtPublishBuildInfo`,        |
|   `rtPromote` (`captureEnv` without secrets)                   |
| - JFrog Plugin / CLI: `jf rt upload`, `build-publish`, promote |
| - REST API: direct calls, manual metadata & error handling     |
| - Store tokens in Jenkins Credentials; never print in logs     |
+----------------------------------------------------------------+
```

__Comment:__ Jenkins integrates with Artifactory in three ways: the Artifactory Plugin (`rtUpload`, `rtPublishBuildInfo`, `rtPromote`), the JFrog Plugin running JFrog CLI (`jf rt upload`, `build-publish`, `build-promote`), or direct REST API calls. Note that plugin steps are not interchangeable. Store scoped, short-lived tokens in Jenkins Credentials—never hardcode them in a Jenkinsfile or print them in logs—and mask secrets if capturing environment variables in build info.

## Slide 19. Best Practices & Anti-Patterns

```slide:two-columns
+----------------------------------------------------------------+
| Working Checklist vs. Common Mistakes                          |
|                                                                |
+-----------------------------+----------------------------------+
| Best Practices              | Anti-Patterns to Avoid           |
|                             |                                  |
| - Build once, promote same  | - Keeping artifacts in Jenkins   |
| - Store outside Jenkins     | - Rebuilding at every stage      |
| - Separate snapshot/release | - Using `latest` in production   |
| - Use immutable IDs/hashes  | - Keeping all versions forever   |
| - Enforce retention & quotas| - Skipping checksum/sig checks   |
| - Scan, sign, store SBOMs   | - Manual copying across envs     |
| - Link commit to deployment | - Secrets in artifacts/env vars  |
| - Test backups & recovery   | - Disabling scanner to pass CI   |
+-----------------------------+----------------------------------+
```

__Comment:__ To wrap up, use this checklist when reviewing pipelines. Build once, store artifacts outside Jenkins, separate mutable snapshots from immutable releases, and deploy by hash or protected tag. Enforce retention with dry runs, verify signatures and SBOMs, and test backups. Avoid classic anti-patterns: relying on Jenkins workspaces, rebuilding per stage, deploying `latest`, copying files manually without audit trails, leaking secrets, or disabling vulnerability scanners just to make a build green.

## Slide 20. Thank You

```slide:section
+----------------------------------------------------------------+
|                                                                |
|   +--------------------------------------------------------+   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                    =Thank You                          |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   +--------------------------------------------------------+   |
|   |                   >>Questions?                         |   |
|   +--------------------------------------------------------+   |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Thank you for your attention. Remember the core rule of artifact management: build once, identify immutably, verify security and provenance, and promote the exact same artifact through controlled gates. What questions do you have?
