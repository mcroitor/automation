# Infrastructure as Code (IaC)

## Slide 1. Infrastructure as Code (IaC)

```slide:title
+----------------------------------------------------------------+
|                                                                |
|                                                                |
|                                                                |
|                                                                |
|                  =Infrastructure as Code (IaC)                 |
|                                                                |
|                                                                |
|                                                                |
+----------------------------------------------------------------+
|                                                                |
|                                                >>[Author Name] |
|                               >>Automation and Scripting, 2026 |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Welcome to today's lesson on Infrastructure as Code, or IaC. In modern software delivery, provisioning servers, networks, and databases manually cannot keep pace with rapid release cycles. Today we will explore the core principles of IaC, compare major tools such as Ansible and Terraform, walk through practical examples, and review best practices for operating infrastructure reliably at scale.

## Slide 2. Section: Introduction to IaC

```slide:section
+----------------------------------------------------------------+
|                                                                |
|   +--------------------------------------------------------+   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                  =Introduction to IaC                  |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   +--------------------------------------------------------+   |
|   |       >>Managing infrastructure through code.          |   |
|   +--------------------------------------------------------+   |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ We begin with the foundations: what Infrastructure as Code means, why it is central to DevOps and CI/CD, and which core principles distinguish it from traditional manual administration.

## Slide 3. What Is Infrastructure as Code?

```slide:content
+----------------------------------------------------------------+
| What Is Infrastructure as Code?                                |
|                                                                |
+----------------------------------------------------------------+
| IaC: managing infrastructure via machine-readable files        |
| - Replaces physical hardware setup and manual GUIs             |
| - Automates deployment, modification, and teardown             |
|                                                                |
| Key role in DevOps and CI/CD                                   |
| - Fast response to changing business requirements              |
| - Identical environments for dev, test, and production         |
|                                                                |
| Provisioning: creating VMs, networks, storage, and DBs         |
|   automatically from declarative configuration files           |
+----------------------------------------------------------------+
```

__Comment:__ Infrastructure as Code is the practice of managing and provisioning computing resources through machine-readable configuration files rather than physical hardware or interactive management consoles. It is a pillar of modern DevOps and CI/CD workflows because teams can spin up, update, or tear down entire environments quickly and repeatably. Provisioning refers specifically to creating infrastructure building blocks such as virtual machines, networks, storage, and databases automatically from code.

## Slide 4. Declarative vs. Imperative Approach

```slide:two-columns
+----------------------------------------------------------------+
| Declarative vs. Imperative Approach                            |
|                                                                |
+-----------------------------+----------------------------------+
| Declarative Approach        | Imperative Approach              |
|                             |                                  |
| - Describes desired end     | - Specifies exact step-by-step   |
|   state of infrastructure   |   commands to run                |
|                             |                                  |
| - System figures out how    | - Operator defines the order     |
|   to reach that state       |   and execution logic            |
|                             |                                  |
| - Easier state tracking     | - Harder to maintain as scale    |
|   and idempotent updates    |   and complexity grow            |
+-----------------------------+----------------------------------+
```

__Comment:__ A fundamental distinction in IaC is between declarative and imperative approaches. In the declarative model, you describe the desired target state—for example, three servers behind a load balancer—and the tool computes the actions required to reach that state. In the imperative model, you write explicit step-by-step instructions explaining how to build and modify each component. Most modern IaC tools favor a declarative style because it makes changes predictable and repeatable.

## Slide 5. Core Concepts & Benefits of IaC

```slide:two-columns
+----------------------------------------------------------------+
| Core Concepts & Benefits of IaC                                |
|                                                                |
+-----------------------------+----------------------------------+
| Core IaC Concepts           | Key Benefits                     |
|                             |                                  |
| - Declarative descriptions  | - Speed and efficiency: rapid    |
| - Version control (Git)     |   deployment and updates         |
| - Full automation           |                                  |
| - Repeatability across      | - Error reduction: fewer manual  |
|   dev, staging, and prod    |   mistakes, peer-reviewed diffs  |
| - Single Source of Truth    |                                  |
|   for all infrastructure    | - Consistency: identical setups  |
|                             |   across every environment       |
+-----------------------------+----------------------------------+
```

__Comment:__ Five concepts underpin effective IaC: declarative configuration, version control so changes can be tracked and rolled back, automation to eliminate manual steps, repeatability across environments, and keeping configuration files as the single source of truth. Together, these practices deliver three major benefits: speed and efficiency when deploying or modifying systems, fewer human errors thanks to automation and code review, and strong consistency between development, testing, and production.

## Slide 6. Section: Tools and Technologies

```slide:section
+----------------------------------------------------------------+
|                                                                |
|   +--------------------------------------------------------+   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                =Tools and Technologies                 |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   +--------------------------------------------------------+   |
|   |         >>Choosing the right tool for the job.         |   |
|   +--------------------------------------------------------+   |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Next, we look at the IaC ecosystem. Different tools solve different parts of the infrastructure lifecycle, so understanding task categories and tool trade-offs is essential before writing code.

## Slide 7. Types of IaC Tasks

```slide:two-columns
+----------------------------------------------------------------+
| Types of IaC Tasks                                             |
|                                                                |
+-----------------------------+----------------------------------+
| Infrastructure Provisioning | Configuration Management         |
|                             |                                  |
| - VMs and containers        | - OS installation and tuning     |
| - Networks (VPC, subnets)   | - App and service installation   |
| - Storage and databases     | - Managing config files          |
| - Load balancers and DNS    | - Users and access permissions   |
| - Security policies and IAM | - Monitoring, logs, and patches  |
|                             |                                  |
|                             |                                  |
|                             |                                  |
+-----------------------------+----------------------------------+
```

__Comment:__ The IaC ecosystem splits responsibilities into two main task types. Infrastructure provisioning focuses on creating and managing foundational resources: virtual machines, containers, VPCs, subnets, routing, databases, load balancers, DNS records, and IAM policies. Configuration management takes over once resources exist, handling OS settings, installing applications and services, writing configuration files, managing user permissions, and applying security updates.

## Slide 8. IaC Ecosystem Overview

```slide:content
+----------------------------------------------------------------+
| IaC Ecosystem Overview                                         |
|                                                                |
+----------------------------------------------------------------+
| Popular tools in the IaC ecosystem:                            |
|                                                                |
| - Terraform: multi-cloud provisioning with HCL                 |
| - Ansible: agentless configuration and app deployment (YAML)   |
| - Puppet: configuration management with DSL (declarative/imp.) |
| - Chef: configuration automation using Ruby recipes            |
| - AWS CloudFormation: native AWS provisioning (JSON / YAML)    |
|                                                                |
| In practice, provisioning and config tools often work together |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Several mature tools dominate the IaC space. Terraform specializes in multi-cloud infrastructure provisioning using HashiCorp Configuration Language. Ansible focuses on agentless configuration management and application deployment with YAML. Puppet uses its own DSL and supports both declarative and imperative styles, while Chef leverages Ruby. AWS CloudFormation is Amazon's native service using JSON or YAML templates. Many teams combine a provisioning tool like Terraform with a configuration tool like Ansible.

## Slide 9. Choosing an IaC Tool

```slide:content
+----------------------------------------------------------------+
| Choosing an IaC Tool                                           |
|                                                                |
+----------------------------------------------------------------+
| Criteria        Terraform   Ansible   CloudForm.  Puppet       |
| -------------------------------------------------------------- |
| Task Type       Provision.  Config.   Provision.  Config.      |
| Cloud Support   Multi       Limited   AWS only    Limited      |
| Learning Curve  Medium      Low       Medium      High         |
| State Mgmt      Yes         No        Yes         No           |
| Agents          No          No        No          Yes          |
| Idempotency     Yes         Yes       Yes         Yes          |
|                                                                |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ When selecting an IaC tool, compare six criteria: primary task type, cloud support, learning curve, state management, agent requirements, and idempotency. All four tools shown here are idempotent, meaning repeated runs do not alter an already-converged system. Terraform and CloudFormation track explicit state for provisioning, whereas Ansible and Puppet focus on configuration. Ansible stands out for its low learning curve and agentless design, while Terraform excels at multi-cloud provisioning.

## Slide 10. Section: Ansible

```slide:section
+----------------------------------------------------------------+
|                                                                |
|   +--------------------------------------------------------+   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                        =Ansible                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   +--------------------------------------------------------+   |
|   |     >>Simple, agentless configuration automation.      |   |
|   +--------------------------------------------------------+   |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Let's examine Ansible in detail—how it communicates with target hosts, how inventories and configuration files are structured, and how playbooks automate server setup.

## Slide 11. Ansible Architecture & Principles

```slide:content
+----------------------------------------------------------------+
| Ansible Architecture & Principles                              |
|                                                                |
+----------------------------------------------------------------+
| - Push-based model: control node sends tasks to target nodes   |
| - Agentless: no client daemon needed on managed hosts          |
| - Transport: communicates over SSH (Linux) or WinRM (Windows)  |
| - Human-readable YAML files describe desired system state      |
|                                                                |
| Core building blocks:                                          |
| - Inventory: defines target hosts and host groups              |
| - Playbooks: describe desired package, service, and file state |
| - Modules: small scripts executing actions on target nodes     |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Ansible operates on a push model: a central control node connects to target servers over SSH on Linux or WinRM on Windows, requiring no pre-installed agent on managed hosts. Configurations are written in YAML playbooks that describe desired resource states, such as installed packages, running services, and files. Under the hood, Ansible dispatches small scripts called modules to target nodes, checks whether each resource matches the expected state, and corrects any discrepancy.

## Slide 12. Installing & Configuring Ansible

```slide:content
+----------------------------------------------------------------+
| Installing & Configuring Ansible                               |
|                                                                |
+----------------------------------------------------------------+
| Install (Ubuntu): sudo apt-get update && apt install ansible   |
|                                                                |
| Inventory (hosts.ini): lists hosts and groups                  |
|   [webservers]       (default groups: all, ungrouped)          |
|   web1.example.com                                             |
|   [dbservers]                                                  |
|   db1.example.com                                              |
|                                                                |
| Config priority (first match wins, no merging):                |
|   ANSIBLE_CONFIG -> ./ansible.cfg -> ~/.ansible.cfg -> /etc/.. |
+----------------------------------------------------------------+
```

__Comment:__ On Ubuntu and most Linux distributions, Ansible installs directly from standard package repositories. Once installed, you define an inventory file listing target hosts and groups; by default it lives at /etc/ansible/hosts, or you can point to a local hosts.ini using -i or ansible.cfg. Note that Ansible always creates two built-in groups: all and ungrouped. For settings, Ansible reads the first configuration file found in priority order—ANSIBLE_CONFIG, current directory, home directory, or /etc/ansible/ansible.cfg—without merging them.

## Slide 13. Playbook Basics

```slide:content/
+----------------------------------------------------------------+
| Playbook Basics                                                |
|                                                                |
+----------------------------------------------------------------+
| Playbook: YAML file containing one or more plays               |
|                                                                |
| - Play: maps a group of hosts to a list of tasks               |
| - Task: executes a single module action on target hosts        |
|   - name: clear description (recommended)                      |
|   - module + parameters (desired state and options)            |
| - become: yes enables privilege escalation (sudo)              |
|                                                                |
| Execution command:                                             |
|   ansible-playbook playbook.yml                                |
+----------------------------------------------------------------+
```

__Comment:__ An Ansible playbook is a YAML document containing one or more plays. Each play targets a host group from the inventory and lists sequential tasks to execute, optionally setting become: yes for sudo privileges. Every task should have a descriptive name along with a module and its arguments. You run the entire automation workflow from the control node with ansible-playbook playbook.yml.

## Slide 14. Playbook Example: Web & DB Setup

```slide:content
+----------------------------------------------------------------+
| Playbook Example: Web & DB Setup                               |
|                                                                |
+----------------------------------------------------------------+
| - name: Install and start Apache on web servers                |
|   hosts: webservers                                            |
|   become: yes                                                  |
|   tasks:                                                       |
|     - name: Install Apache                                     |
|       apt: { name: apache2, state: present, update_cache: yes }|
|     - name: Start and enable Apache service                    |
|       service: { name: apache2, state: started, enabled: yes } |
|                                                                |
| Second play targets hosts: dbservers for mysql-server          |
+----------------------------------------------------------------+
```

__Comment:__ Here is a practical multi-play playbook from the lesson. The first play targets the webservers group with elevated privileges, uses the apt module to ensure apache2 is present after updating the package cache, and uses the service module to start Apache and enable it at boot. A second play in the same file targets dbservers to install and start mysql-server in an identical declarative style.

## Slide 15. Essential Ansible Modules

```slide:content
+----------------------------------------------------------------+
| Essential Ansible Modules                                      |
|                                                                |
+----------------------------------------------------------------+
| - apt: manage packages on Debian and Ubuntu systems            |
| - yum: manage packages on RedHat and CentOS systems            |
| - service: start, stop, restart, and enable system services    |
| - copy: transfer static files from control node to targets     |
| - template: render Jinja2 config templates with variables      |
| - command: run commands directly without a shell               |
| - shell: execute commands through a remote shell (pipes, env)  |
|                                                                |
| Prefer dedicated modules over command/shell for idempotency    |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Ansible ships with hundreds of modules, and seven cover most daily administration tasks: apt and yum for package management, service for daemon lifecycle, copy for static files, template for dynamic Jinja2 configuration files, and command or shell when no built-in module fits. As a rule, prefer specialized declarative modules over raw command or shell calls because dedicated modules check system state and guarantee idempotency.

## Slide 16. Section: Terraform

```slide:section
+----------------------------------------------------------------+
|                                                                |
|   +--------------------------------------------------------+   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                       =Terraform                       |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   +--------------------------------------------------------+   |
|   |        >>Declarative multi-cloud provisioning.         |   |
|   +--------------------------------------------------------+   |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Now we shift from configuration management to infrastructure provisioning with Terraform—the industry standard for creating and managing cloud resources across AWS, Azure, Google Cloud, and beyond.

## Slide 17. Core Terraform Concepts

```slide:content
+----------------------------------------------------------------+
| Core Terraform Concepts                                        |
|                                                                |
+----------------------------------------------------------------+
| - Providers: plugins for clouds and services (AWS, Azure, GCP) |
|   Expose resource types and data sources for each platform     |
|                                                                |
| - Resources: core building blocks (VMs, VPCs, databases, DNS)  |
|                                                                |
| - Configuration Files (.tf): declarative HCL describing the    |
|   desired infrastructure state                                 |
|                                                                |
| - State (terraform.tfstate): records current live resources    |
|   Used to compute diffs for create, update, and delete plans   |
+----------------------------------------------------------------+
```

__Comment:__ Terraform is built around four concepts. Providers are plugins that translate HCL declarations into API calls for specific platforms such as AWS, Azure, or GCP. Resources are the individual infrastructure objects you create and manage. Configuration files with the .tf extension describe your desired architecture in HCL. Finally, the state file—by default terraform.tfstate—maps your configuration to real-world resources so Terraform knows what to create, modify, or destroy on each run.

## Slide 18. HashiCorp Configuration Language (HCL)

```slide:content
+----------------------------------------------------------------+
| HashiCorp Configuration Language (HCL)                         |
|                                                                |
+----------------------------------------------------------------+
| Install: download binary archive and move to /usr/local/bin/   |
|                                                                |
| HCL core language constructs:                                  |
| - Block: container for configuration (resource, variable, ...) |
| - Attribute: key = value pair inside a block                   |
| - Variable: input parameter passed into configuration          |
| - Expression: literals, variables, and functions               |
|                                                                |
| Syntax:  <block_type> "<block_name>" {                         |
|            <attribute_key> = <attribute_value> }               |
+----------------------------------------------------------------+
```

__Comment:__ Terraform configurations are written in HCL, a declarative language designed to be readable by both engineers and machines. Installing Terraform requires only placing its single binary into your system PATH. In HCL, every configuration consists of blocks—such as resource, provider, variable, or output—containing key-value attributes, parameterized by variables and computed with expressions.

## Slide 19. Practical Example 1: AWS Network & Security

```slide:content
+----------------------------------------------------------------+
| Practical Example 1: AWS Network & Security                    |
|                                                                |
+----------------------------------------------------------------+
| main.tf defines provider and isolated AWS network stack:       |
| - terraform / required_providers: pins hashicorp/aws ~> 5.0    |
| - aws_vpc: private network 10.0.0.0/16 with DNS support        |
| - aws_subnet: 10.0.1.0/24 with public IP on launch             |
| - aws_internet_gateway + aws_route_table: 0.0.0.0/0 routing    |
| - aws_route_table_association: links subnet to route table     |
| - aws_security_group: allows inbound HTTP (80) and SSH (22)    |
|                                                                |
| Resources reference attributes like aws_vpc.main.id            |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Our first Terraform example provisions a complete virtual network and web server in AWS. First, the required_providers block pins the AWS provider version, and the provider block selects us-west-2. Next, we declare a VPC, a subnet, an internet gateway, a route table with a default route, and a route table association, plus a security group opening ports 80 and 22. Notice how referencing aws_vpc.main.id automatically tells Terraform the dependency order without manual scripting.

## Slide 20. Practical Example 1: EC2 Instance & Outputs

```slide:content
+----------------------------------------------------------------+
| Practical Example 1: EC2 Instance & Outputs                    |
|                                                                |
+----------------------------------------------------------------+
| resource "aws_instance" "web" {                                |
|   ami                    = "ami-0c55b159cbfafe1d0"             |
|   instance_type          = "t2.micro"                          |
|   vpc_security_group_ids = [aws_security_group.web.id]         |
|   subnet_id              = aws_subnet.main.id                  |
|   user_data              = <<-EOF ... install httpd ... EOF    |
| }                                                              |
|                                                                |
| output "instance_public_ip" {                                  |
|   value = aws_instance.web.public_ip }                         |
+----------------------------------------------------------------+
```

__Comment:__ Building on that network, the aws_instance resource launches an Amazon Linux 2 t2.micro instance attached to our subnet and security group. A user_data bootstrap script installs, starts, and enables httpd with a sample index page on first boot. Finally, an output block exposes the assigned public IP address after deployment so operators or downstream pipelines can inspect or use it immediately.

## Slide 21. Practical Example 2: Variables & Data Sources

```slide:two-columns
+----------------------------------------------------------------+
| Practical Example 2: Variables & Data Sources                  |
|                                                                |
+-----------------------------+----------------------------------+
| variables.tf & .tfvars      | main.tf Reuse & Data Sources     |
|                             |                                  |
| - variable blocks declare   | - References inputs via var.*    |
|   type and default values   |   (var.region, var.environment)  |
|   (region, instance_type,   | - Dynamic tags with interpolation|
|   environment, project)     | - data "aws_ami" queries latest  |
| - terraform.tfvars supplies |   Amazon Linux AMI dynamically   |
|   env-specific values       |   instead of hardcoding IDs      |
|   without editing main.tf   |                                  |
|                             |                                  |
+-----------------------------+----------------------------------+
```

__Comment:__ Hardcoding values makes configurations brittle. Example 2 separates parameters into variables.tf—defining region, instance_type, environment, and project_name—and supplies production values in terraform.tfvars without touching main.tf. It also replaces the static AMI ID with a data "aws_ami" block that queries AWS for the latest Amazon Linux 2 image automatically, keeping configurations portable across regions and environments.

## Slide 22. Basic Terraform Workflow Commands

```slide:two-columns
+----------------------------------------------------------------+
| Basic Terraform Workflow Commands                              |
|                                                                |
+-----------------------------+----------------------------------+
| Core Lifecycle              | Inspection & State               |
|                             |                                  |
| - terraform init            | - terraform refresh              |
|   Download providers        |   Sync state with real infra     |
| - terraform validate / fmt  | - terraform show [-json]         |
|   Check syntax & formatting |   Inspect current state or plan  |
| - terraform plan            | - terraform import               |
|   Preview execution changes |   Adopt existing cloud resources |
| - terraform apply / destroy | - terraform state list / show    |
|   Apply or delete stack     |   Inspect resources in state     |
+-----------------------------+----------------------------------+
```

__Comment:__ Daily Terraform work follows a clear command lifecycle: init downloads required providers, validate and fmt check syntax and formatting, plan previews exact additions, changes, and deletions, apply executes them, and destroy tears down the stack. For ongoing operations, refresh synchronizes state with cloud APIs, show inspects state or saved plan files, import brings manually created resources under Terraform management, and terraform state subcommands let you inspect tracked resources.

## Slide 23. Section: IaC Best Practices

```slide:section
+----------------------------------------------------------------+
|                                                                |
|   +--------------------------------------------------------+   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                    =IaC Best Practices                 |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   +--------------------------------------------------------+   |
|   |   >>Operating infrastructure code safely at scale.     |   |
|   +--------------------------------------------------------+   |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Writing configuration files is only the first step. Running IaC safely in production teams requires disciplined practices around version control, security, modularity, testing, state management, and compliance.

## Slide 24. Code Management & Repository Structure

```slide:two-columns
+----------------------------------------------------------------+
| Code Management & Repository Structure                         |
|                                                                |
+-----------------------------+----------------------------------+
| Git Workflow & Versioning   | Recommended Directory Layout     |
|                             |                                  |
| - Store all IaC in Git      | infrastructure/                  |
| - Conventional commits &    |   environments/                  |
|   release tags              |     dev/  staging/  prod/        |
| - Git Flow or GitHub Flow   |   modules/                       |
|   - Feature branches        |     network/ compute/ database/  |
|   - PR/MR code reviews      |   shared/                        |
|   - Protected prod branches |     variables.tf  outputs.tf     |
|                             |   README.md                      |
+-----------------------------+----------------------------------+
```

__Comment:__ Treat infrastructure code with the same rigor as application code. Store everything in Git with conventional commits, release tags, feature branches, pull requests for peer review, and protected production branches. Organize repositories cleanly by separating environment entrypoints—dev, staging, and prod—from reusable building blocks in a modules directory and common definitions in shared.

## Slide 25. IaC Security

```slide:content
+----------------------------------------------------------------+
| IaC Security                                                   |
|                                                                |
+----------------------------------------------------------------+
| Secret Management: never hardcode credentials in IaC files     |
| - Use env vars, HashiCorp Vault, or AWS Secrets Manager        |
| - Add sensitive files (.tfvars, state, keys) to .gitignore     |
|                                                                |
| Principle of Least Privilege                                   |
| - Prefer IAM roles and temporary tokens over static user keys  |
| - Audit access permissions regularly                           |
|                                                                |
| Automated Static Security Scanning                             |
| - Checkov, tfsec, and KICS detect misconfigurations early      |
+----------------------------------------------------------------+
```

__Comment:__ Security mistakes in IaC quickly propagate into live infrastructure. Never commit passwords, API keys, or secrets into repositories—inject them via environment variables or dedicated secret stores like HashiCorp Vault and AWS Secrets Manager, and keep sensitive files out of Git with .gitignore. Enforce least privilege using IAM roles and short-lived tokens, and run static security scanners such as Checkov, tfsec, or KICS before changes ever reach production.

## Slide 26. Modularity, Reusability & Naming

```slide:content
+----------------------------------------------------------------+
| Modularity, Reusability & Naming                               |
|                                                                |
+----------------------------------------------------------------+
| Modularity & DRY (Don't Repeat Yourself)                       |
| - One module = one logical responsibility, versioned           |
| - Explicit inputs/outputs; reuse variables and data sources    |
|                                                                |
| Documentation & Naming Conventions                             |
| - Maintain module READMEs, architecture diagrams, runbooks     |
| - Comment non-obvious intent in configuration blocks           |
| - kebab-case for resource names (web-server-sg)                |
| - snake_case for variables (instance_type)                     |
| - Consistent prefixes: ${project}-${environment}-resource      |
+----------------------------------------------------------------+
```

__Comment:__ To avoid duplicated and fragile configurations, follow the DRY principle: build versioned modules where each module serves a single logical purpose with clear input and output contracts. Pair modular design with strong documentation—READMEs, architecture diagrams, runbooks, and concise code comments—and enforce consistent naming conventions such as kebab-case for cloud resources, snake_case for HCL variables, and standardized project-environment prefixes.

## Slide 27. Multi-Level Testing & CI/CD

```slide:two-columns
+----------------------------------------------------------------+
| Multi-Level Testing & CI/CD                                    |
|                                                                |
+-----------------------------+----------------------------------+
| Testing Pyramid for IaC     | CI/CD Pipeline Automation        |
|                             |                                  |
| - Syntax & lint:            | GitHub Actions on PR / push:     |
|   terraform validate,       | 1. terraform fmt -check          |
|   ansible-lint              | 2. terraform validate            |
| - Static & unit tests:      | 3. checkov -d . (security scan)  |
|   Terratest, Kitchen-TF     |                                  |
| - Integration & E2E tests:  | Delivery rules:                  |
|   deploy to test env and    | - Auto plan on PRs; auto apply   |
|   verify live app behavior  |   on merge + prod approval gate  |
+-----------------------------+----------------------------------+
```

__Comment:__ Reliable IaC relies on multi-level testing integrated directly into CI/CD. Start with fast syntax and style checks like terraform fmt -check, terraform validate, and ansible-lint, followed by static security analysis with Checkov. For deeper verification, frameworks like Terratest and Kitchen-Terraform deploy temporary resources to run integration and end-to-end checks. In CI/CD pipelines, run plan automatically on pull requests and require manual approval gates before applying changes to production.

## Slide 28. Environment Management & Drift Detection

```slide:two-columns
+----------------------------------------------------------------+
| Environment Management & Drift Detection                       |
|                                                                |
+-----------------------------+----------------------------------+
| Environment Isolation       | Monitoring & Drift Detection     |
|                             |                                  |
| - Separate state per env    | - Audit log all apply runs       |
|   (workspaces or folders)   | - Send alerts to Slack / Teams   |
| - Environment-specific vars | - Track live infra dashboards    |
|                             |                                  |
| Gradual Deployment          | Detecting Configuration Drift:   |
| - dev -> staging -> prod    | - Scheduled terraform plan runs  |
| - Blue-Green or Canary      | - Automated drift alerts and     |
|   strategies + approvals    |   Driftctl code-vs-cloud checks  |
+-----------------------------+----------------------------------+
```

__Comment:__ Keep development, staging, and production isolated with separate state files and environment-specific variables, promoting changes gradually using approval gates and safe rollout patterns like blue-green or canary deployments. Once deployed, log every apply operation, notify teams in chat channels, and run scheduled terraform plan checks or tools like Driftctl to detect drift whenever someone modifies a cloud resource outside IaC.

## Slide 29. Performance, Remote State & Compliance

```slide:two-columns
+----------------------------------------------------------------+
| Performance, Remote State & Compliance                         |
|                                                                |
+-----------------------------+----------------------------------+
| Performance & Remote State  | Compliance & Policy as Code      |
|                             |                                  |
| - Parallelism & split stacks| - Define guardrails in code:     |
|   into smaller components   |   - Open Policy Agent (OPA)      |
| - Remote backend: S3,       |   - Sentinel (Terraform Ent.)    |
|   Consul, Terraform Cloud   |   - AWS Config / Azure Policy    |
| - Enable state locking to   |                                  |
|   prevent concurrent edits  | - Automated compliance scans     |
| - Regular state backups     | - Reports for SOC2, PCI DSS      |
|                             |                                  |
+-----------------------------+----------------------------------+
```

__Comment:__ As infrastructure grows, split monolithic configurations into smaller independent stacks and tune parallelism for faster execution. Always move Terraform state out of local disks into a remote backend—such as S3, Consul, or Terraform Cloud—with state locking and regular backups to prevent team conflicts or corruption. Finally, enforce organizational standards automatically using Policy as Code tools like Open Policy Agent, Sentinel, AWS Config Rules, or Azure Policy to stay continuously compliant with SOC2 or PCI DSS.

## Slide 30. Summary: IaC Checklist

```slide:content
+----------------------------------------------------------------+
| Summary: IaC Checklist                                         |
|                                                                |
+----------------------------------------------------------------+
| - Use Terraform for multi-cloud provisioning (tracks state)    |
| - Use Ansible for agentless configuration & app deployment     |
| - Keep 100% of infrastructure code in Git with PR reviews      |
| - Never commit secrets; run static scanners in CI pipelines    |
| - Isolate environments, use remote state locking, detect drift |
| - Modularize with DRY principles and enforce Policy as Code    |
|                                                                |
| Goal: fast, repeatable, auditable infrastructure delivery      |
|                                                                |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ To summarize today's topic: pair Terraform for declarative provisioning with Ansible for agentless configuration management when needed. Keep all configurations in Git behind code review, keep secrets out of code, scan and test automatically in CI/CD, isolate environment states in locked remote backends, and continuously monitor for drift and policy compliance.

## Slide 31. Further Reading & Tools

```slide:content
+----------------------------------------------------------------+
| Further Reading & Tools                                        |
|                                                                |
+----------------------------------------------------------------+
| Books & Official Docs                                          |
| - Morris, K. Infrastructure as Code (O'Reilly, 2020)           |
| - Brikman / Sato, Y. Terraform: Up and Running (O'Reilly)      |
| - Heap, T. Ansible for DevOps (2020)                           |
| - Terraform & Ansible Official Documentation                   |
|                                                                |
| Testing & Static Analysis Ecosystem                            |
| - Terratest, Kitchen-Terraform (integration testing)           |
| - Checkov, TFLint, Ansible Lint (security and linting)         |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ For deeper study, start with the official Terraform and Ansible documentation alongside classic books such as Kief Morris's Infrastructure as Code and Ansible for DevOps. To build hands-on quality gates in your labs and projects, explore Terratest and Kitchen-Terraform for testing, and Checkov, TFLint, and Ansible Lint for static analysis.

## Slide 32. Thank You / Questions?

```slide:section
+----------------------------------------------------------------+
|                                                                |
|   +--------------------------------------------------------+   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                         =Thank You                     |   |
|   |                                                        |   |
|   |                                                        |   |
|   |                                                        |   |
|   +--------------------------------------------------------+   |
|   |                        =Questions?                     |   |
|   +--------------------------------------------------------+   |
|                                                                |
+----------------------------------------------------------------+
```

__Comment:__ Thank you for your attention. I am happy to take any questions on Infrastructure as Code, Ansible, Terraform, or best practices before we move to the practical lab exercises.
