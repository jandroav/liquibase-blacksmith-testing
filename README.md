# Liquibase Blacksmith Testing

A simple Maven Java application demonstrating Blacksmith's sticky disk caching capabilities for POC purposes.

## Table of Contents

- [Overview](#overview)
- [What Are Blacksmith Sticky Disks?](#what-are-blacksmith-sticky-disks)
- [Performance Benefits](#performance-benefits)
- [Project Structure](#project-structure)
- [Sticky Disk Configuration](#sticky-disk-configuration)
- [Monitoring Disk Space in Blacksmith UI](#monitoring-disk-space-in-blacksmith-ui)
- [Running the POC](#running-the-poc)
- [Expected Results](#expected-results)
- [Technical Details](#technical-details)
- [Limitations](#limitations)

## Overview

This repository demonstrates how Blacksmith's sticky disk feature can dramatically improve CI/CD build times by persisting Maven dependencies and workspace content across workflow runs. The POC uses a simple Java application with multiple dependencies to create measurable cache sizes visible in the Blacksmith UI.

## What Are Blacksmith Sticky Disks?

Sticky disks are persistent storage volumes that maintain state across GitHub Actions jobs. Unlike GitHub's standard cache action, sticky disks:

- Provide **3-second access times** (vs ~66 seconds for GitHub Actions cache)
- Achieve **400+ MB/s retrieval speeds** (vs ~90 MB/s for standard cache)
- Store data on a **Ceph cluster built on NVMe drives**
- Mount filesystems as **ext4** for native performance
- Clone and mount the **last committed snapshot** at job start
- Automatically commit changes after job completion

### Architecture

Storage requests are proxied through agents to a Ceph cluster. Each disk is identified by a unique key, and the system maintains snapshots that are cloned for each job run.

## Performance Benefits

| Solution | Cache Size | Access Time | Speed |
|----------|-----------|-------------|-------|
| GitHub Actions Cache | 6GB | ~66 seconds | ~90 MB/s |
| Blacksmith Cache | 6GB | ~15 seconds | - |
| **Sticky Disks** | 6GB | **3 seconds** | **400+ MB/s** |

## Project Structure

```
liquibase-blacksmith-testing/
├── .github/
│   └── workflows/
│       └── blacksmith-stickydisk.yml    # Workflow with sticky disk configuration
├── src/
│   ├── main/java/com/liquibase/demo/
│   │   └── App.java                     # Simple Java application
│   └── test/java/com/liquibase/demo/
│       └── AppTest.java                 # JUnit 5 tests
├── pom.xml                               # Maven configuration with dependencies
└── README.md                             # This file
```

## Sticky Disk Configuration

This POC uses **two sticky disks** to demonstrate different caching strategies:

### Sticky Disk 1: Maven Dependencies

```yaml
- name: Setup Maven Dependencies Sticky Disk
  uses: useblacksmith/stickydisk@v1
  with:
    key: maven-deps-${{ runner.os }}
    path: ~/.m2/repository
```

**Purpose**: Caches all downloaded Maven dependencies
**Expected Size**: 50-200 MB (depending on dependencies)
**Benefits**: Eliminates repeated downloads of Guava, Commons Lang, SLF4J, Logback, JUnit

### Sticky Disk 2: Workspace Content

```yaml
- name: Setup Workspace Sticky Disk
  uses: useblacksmith/stickydisk@v1
  with:
    key: workspace-${{ github.repository }}
    path: ${{ github.workspace }}
```

**Purpose**: Persists entire workspace including source code and compiled artifacts
**Expected Size**: Variable (includes target/ directory with compiled classes)
**Benefits**: Preserves build state across runs

## Monitoring Disk Space in Blacksmith UI

To view sticky disk usage in the Blacksmith dashboard:

1. **Navigate to Blacksmith UI**: Log into your Blacksmith account at https://app.blacksmith.sh
2. **Select Your Repository**: Find `liquibase-blacksmith-testing` in your repositories list
3. **View Cache Metrics**: Look for the "Sticky Disks" or "Cache" section in the dashboard
4. **Monitor Disk Usage**: You'll see:
   - Disk key names (`maven-deps-linux`, `workspace-jandroav/liquibase-blacksmith-testing`)
   - Current size of each sticky disk
   - Last access time
   - Total storage used

### What to Expect

After the first workflow run:
- **Maven deps disk**: ~100-150 MB (initial dependency download)
- **Workspace disk**: ~20-50 MB (source + compiled artifacts)

After subsequent runs:
- Both disks will show consistent sizes
- Access times will drop to ~3 seconds
- Build times will significantly decrease

## Running the POC

### Prerequisites

- GitHub repository with Blacksmith integration enabled
- Java 17 configured in your workflow
- Blacksmith runners available

### Steps

1. **Push code to GitHub**:
   ```bash
   git add .
   git commit -m "Add Blacksmith sticky disk POC"
   git push origin main
   ```

2. **Observe First Run**:
   - Navigate to Actions tab in GitHub
   - Watch "Blacksmith Sticky Disk Demo" workflow
   - Note the "Cache Info - Before Build" shows empty/small cache
   - Maven will download all dependencies (~100-150 MB)
   - Build completes and populates both sticky disks

3. **Trigger Second Run**:
   - Push another commit or manually trigger workflow
   - Observe sticky disks are mounted in ~3 seconds
   - Maven dependencies are immediately available
   - Build time significantly reduced

4. **Check Blacksmith UI**:
   - Log into Blacksmith dashboard
   - View disk usage metrics
   - Verify both sticky disks show expected sizes

## Expected Results

### First Run
```
Cache Info - Before Build:
  Maven repo not yet created
  Workspace: ~5 MB

Maven downloads dependencies...
Build time: 60-90 seconds

Cache Info - After Build:
  Maven repo: ~120 MB
  Workspace: ~30 MB
  Target: ~5 MB
```

### Subsequent Runs
```
Cache Info - Before Build:
  Maven repo: ~120 MB (instantly available)
  Workspace: ~30 MB (instantly available)

Maven uses cached dependencies...
Build time: 20-30 seconds

Cache Info - After Build:
  Maven repo: ~120 MB (consistent)
  Workspace: ~30 MB (updated with new artifacts)
```

### Build Output

The application logs demonstrate successful execution:
```
[INFO] Starting Liquibase Blacksmith Testing Application
Hello from Liquibase Blacksmith Testing!
[INFO] Blacksmith Features:
[INFO]   - Sticky Disk Caching
[INFO]   - Maven Dependency Management
[INFO]   - Fast Build Times
[INFO] Application completed successfully
```

## Technical Details

### Maven Dependencies

The project includes several dependencies to create meaningful cache sizes:

- **JUnit 5** (junit-jupiter): Testing framework
- **Guava** (33.0.0-jre): Google's core Java libraries (~2.7 MB)
- **Commons Lang3** (3.14.0): Apache utility classes (~600 KB)
- **SLF4J** (2.0.11): Logging facade (~60 KB)
- **Logback** (1.4.14): Logging implementation (~700 KB)

Total transitive dependencies: ~15-20 artifacts, ~100-150 MB

### Workflow Features

- **Runner**: `ubuntu-latest-8-cores` for faster builds
- **Triggers**: Push to main, PRs, manual workflow dispatch
- **Java**: OpenJDK 17 (Temurin distribution)
- **Maven Commands**:
  - `mvn clean install`: Full build with dependencies
  - `mvn test`: Run unit tests
  - `mvn package`: Create JAR artifact
- **Disk Monitoring**: Pre/post build size reporting

## Limitations

- **Maximum Disks**: Up to 5 sticky disks per job
- **Auto-Eviction**: Sticky disk entries automatically evicted after 7 days of inactivity
- **Current Status**: Sticky disks are in **Beta** (stable API, potential edge cases)
- **Container Mode**: Requires privileged mode and specific environment variables when running in containers

## Key Takeaways

1. **Dramatic Speed Improvement**: 3-second cache access vs 66 seconds
2. **Persistent State**: Both dependencies and workspace content maintained across runs
3. **Simple Configuration**: Just two parameters (key + path) per sticky disk
4. **Visibility**: Disk usage monitored in Blacksmith UI dashboard
5. **Automatic Management**: Snapshots and commits handled automatically
6. **Cost Effective**: Reduces runner time by eliminating repeated downloads

## Resources

- [Blacksmith Sticky Disks Documentation](https://docs.blacksmith.sh/blacksmith-caching/dependencies-sticky-disks)
- [Sticky Disk GitHub Action](https://github.com/useblacksmith/stickydisk)
- [Blacksmith Dashboard](https://app.blacksmith.sh)

## License

This is a POC demonstration project for Liquibase's evaluation of Blacksmith sticky disks.
