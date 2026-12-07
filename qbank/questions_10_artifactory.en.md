# Questions on "Artifact Storage"

1. Which principle helps ensure that the same content is used in both test and production environments?
   - [x] Build an artifact once and use it at every stage
   - [ ] Rebuild the project with settings selected separately for each environment
   - [ ] Publish different builds under the same tag for all environments
   - [ ] Store files only in temporary Jenkins agent workspaces

2. What distinguishes a package from an artifact in general?
   - [x] A package is an ecosystem-specific artifact with metadata such as its name, version, and dependencies when applicable
   - [ ] A package is any CI result, even if it has no version or package ecosystem format
   - [ ] A package must contain at least one external dependency to be installed
   - [ ] A package is a repository for binaries in different formats, not an individual artifact

3. How does a specialized package registry typically differ from a universal artifact manager?
   - [x] A registry targets one ecosystem, while a manager supports different package types
   - [ ] A registry stores source code, while a manager stores only compiled binaries
   - [ ] A registry supports different formats, while a manager supports only one protocol
   - [ ] A manager only routes requests, while a registry always stores all files locally

4. How does SemVer build metadata, such as `+build.42`, affect version precedence?
   - [x] It does not affect SemVer version precedence
   - [ ] It increments the PATCH number with each build change
   - [ ] It indicates that the version is incompatible with the previous one
   - [ ] It always indicates a pre-release version

5. Which identifier is preferable for specifying the exact contents of a container image during deployment?
   - [x] The image digest, which uniquely identifies its contents
   - [ ] The `latest` tag, which can point to different contents over time
   - [ ] The Git branch name, which can change after the build
   - [ ] The Jenkins build number, which is unique only within a job

6. What does a Maven version with the `-SNAPSHOT` suffix mean?
   - [x] A version under development for which new interim builds may be published
   - [ ] An immutable release version that cannot be overwritten after publication
   - [ ] The checksum of a published container image
   - [ ] A version that has been retired and is no longer deployed

7. An artifact has passed testing in staging. How should it be prepared for production while preserving the identity of the tested contents?
   - [x] Promote the same artifact to the next stage without rebuilding it
   - [ ] Rebuild the application with production settings and run the tests again
   - [ ] Change the tested contents and assign them a release version
   - [ ] Create a new build from the same commit instead of using the tested artifact

8. What requirement for promotion to production is established by the process described in the material?
   - [x] Promotion requires approval and an audit record
   - [ ] The pipeline may publish any artifact directly to production without approval
   - [ ] Approval is given after deployment to confirm that it succeeded
   - [ ] The artifact is rebuilt with production settings before publication

9. How does a remote (proxy) repository work?
   - [x] It caches external files and fetches them from the source on a cache miss
   - [ ] It combines repositories and routes requests without storing files
   - [ ] It synchronizes internally produced artifacts between Artifactory sites
   - [ ] It stores only artifacts built within the company

10. What is the primary role of a virtual repository?
    - [x] Provide a single endpoint and route requests to the appropriate repositories
    - [ ] Store its own binaries instead of using local repositories
    - [ ] Cache files from an external source on the client's first request
    - [ ] Synchronize the contents of local repositories between Artifactory sites

11. What characterizes an Artifactory federated repository?
    - [x] A local repository that synchronizes across Artifactory sites
    - [ ] It routes requests but does not store or synchronize artifacts
    - [ ] It caches packages only from an external registry
    - [ ] It stores metadata but not the binary artifacts themselves

12. Which data should be included in a consistent backup of an artifact manager?
    - [x] Metadata, binary storage, configuration, and encryption keys
    - [ ] Binary objects only, along with their checksums and release tags
    - [ ] The metadata database and Jenkins logs, but not the artifact files
    - [ ] Configuration and agent workspaces, but not the database or keys

13. What is the purpose of a dry run of a cleanup policy?
    - [x] Show what the rule would delete without actually deleting artifacts
    - [ ] Restore versions that were previously deleted from the storage
    - [ ] Automatically move the latest versions to the release repository
    - [ ] Check whether an external registry is available before clearing the cache

14. Why should artifacts be deleted through the repository manager rather than directly from the file system?
    - [x] Direct deletion can cause files and metadata to become inconsistent
    - [ ] The manager automatically rebuilds versions deleted from disk
    - [ ] The file system cannot store repository binary objects
    - [ ] Deleting through the manager permanently preserves a copy of every artifact

15. How should you verify an artifact's integrity and trust in its signer before deployment?
    - [x] Compare the hash and verify the signature of a trusted signer
    - [ ] Compare a hash obtained from the same untrusted source
    - [ ] Check that a signature exists without verifying trust in the signer
    - [ ] Rebuild the project from the same branch and compare only the tag name

16. Why should artifact scanning be repeated on a schedule, even after publication?
    - [x] New vulnerability information may become available after publication
    - [ ] The scanner automatically fixes vulnerabilities and changes the published version
    - [ ] An artifact's signature expires after the scanner's first run
    - [ ] Scheduled scanning replaces the checks performed before promotion

17. What is an SBOM?
    - [x] A machine-readable list of software components and dependencies
    - [ ] A log of repository user activity and permission changes
    - [ ] A checksum used to verify a container image's contents
    - [ ] A plan for deploying an application across environments

18. How should environment variables be handled when publishing build information (build info)?
    - [x] Exclude secrets and publish only the necessary, safe values
    - [ ] Add all variables to build info, relying on masking only in Jenkins logs
    - [ ] Store secrets in artifact properties for build auditing
    - [ ] Publish hashes of all variables without checking for secrets

19. Which sequence represents the artifact traceability chain in the CI/CD process described here?
    - [x] Commit → CI run → build info → artifact/hash → promotion → deployment
    - [ ] Commit → CI run → artifact → promotion → deployment (without build info or a hash)
    - [ ] CI run → commit → build info → artifact/hash → promotion → deployment
    - [ ] Commit → CI run → build info → artifact/hash → deployment → promotion

20. Which of the following is not an artifact created or stored by automation tasks?
    - [x] A Git commit SHA that identifies source code
    - [ ] A JAR file produced by a project build
    - [ ] A container image published after a build
    - [ ] A report saved after running tests
