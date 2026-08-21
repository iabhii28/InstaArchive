# Insta Archive

<p align="center">
  <strong>A modern Android toolkit for managing, inspecting, and comparing Instagram / Threads MetaConfig files.</strong>
</p>

<p align="center">
  <a href="#features">Features</a> •
  <a href="#installation">Installation</a> •
  <a href="#building-from-source">Build</a> •
  <a href="#contributing">Contributing</a> •
  <a href="#license">License</a>
</p>

---

## Overview

**Insta Archive** is an open-source Android utility designed for working with Instagram and Threads **MetaConfig files**.

The application provides a collection of tools for importing, viewing, validating, comparing, merging, cleaning, and formatting JSON-based MetaConfig and ID mapping files.

The project is designed with a strong focus on:

- Privacy
- Local processing
- Performance
- Simplicity
- Modern Android UI
- Reliable file handling

Your MetaConfig files are processed locally by the application for the core functionality.

---

## Features

### MetaConfig Tools

| Tool | Description |
|------|-------------|
| **Merge MetaConfig** | Merge multiple MetaConfig JSON files into a single file. |
| **Compare MetaConfig** | Compare two MetaConfig files and identify changes. |
| **MetaConfig Validator** | Validate MetaConfig JSON structure and detect invalid data. |
| **MetaConfig Cleaner** | Clean unnecessary or redundant MetaConfig data. |
| **MetaConfig Info** | Inspect information and statistics about a MetaConfig file. |

### JSON Tools

| Tool | Description |
|------|-------------|
| **JSON Viewer** | Browse JSON files in a structured, expandable interface. |
| **JSON Formatter** | Format and beautify JSON files. |
| **JSON Creator** | Create and export valid JSON files. |

### Mapping Tools

| Tool | Description |
|------|-------------|
| **Mapping Viewer** | View and search ID mapping information. |
| **Mapping Comparison** | Compare two ID mapping files and identify changes. |

---

## File Support

Insta Archive uses Android's native file picker and validates files before processing them.

### JSON Files

JSON-based tools only accept valid:

```text
*.json
```
