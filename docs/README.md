# Documentation Overview

Welcome to The Amazing Labyrinth game server documentation. This directory contains comprehensive guides for developers, operators, and contributors.

## 📚 Documentation Index

### Quick Start
- **[Main README](../README.md)** - Project overview, quick start, and features

### For Developers

- **[Architecture Guide](ARCHITECTURE.md)** - Detailed system architecture, design patterns, and decisions
  - Hexagonal Architecture overview
  - Layer responsibilities
  - Domain-Driven Design principles
  - Event-driven architecture
  - Extension points

- **[API Guide](API.md)** - WebSocket API usage and examples
  - Connection flow
  - All commands and events
  - Client implementation examples
  - Best practices
  - See also: [AsyncAPI Specification](websocket-protocol.yaml)

- **[Testing Guide](TESTING.md)** - Testing strategies and best practices
  - Test structure and organization
  - Testing by layer
  - Test helpers and utilities
  - Code coverage guidelines
  - Debugging techniques

- **[Contributing Guide](CONTRIBUTING.md)** - How to contribute to the project
  - Development setup
  - Code standards
  - Workflow guidelines
  - Submitting changes

### For Operators

- **[Configuration Guide](CONFIGURATION.md)** - Complete configuration reference
  - All configuration properties
  - Environment-specific setups
  - Security considerations
  - Troubleshooting configuration issues

- **[Deployment Guide](DEPLOYMENT.md)** - Production deployment instructions
  - Building for production
  - Deployment scenarios (VM, Docker, Kubernetes, Cloud)
  - Reverse proxy setup (Nginx, Apache)
  - SSL/TLS configuration
  - Monitoring and logging
  - Performance tuning

- **[Troubleshooting Guide](TROUBLESHOOTING.md)** - Common issues and solutions
  - Quick diagnostics
  - Common problems and fixes
  - Debugging techniques
  - Log interpretation
  - Emergency procedures

## 📖 Documentation Map

```
crazy-labyrinth-gameserver/
├── README.md                    # Start here!
└── docs/
    ├── gameserver-spec.yaml     # Formal API specification (AsyncAPI)
    ├── README.md                # This file
    ├── ARCHITECTURE.md          # System design and patterns
    ├── API.md                   # API usage guide
    ├── CONFIGURATION.md         # Configuration reference
    ├── DEPLOYMENT.md            # Deployment instructions
    ├── TESTING.md               # Testing guidelines
    ├── TROUBLESHOOTING.md       # Problem solving
    └── CONTRIBUTING.md          # Contribution guide
```
## 🔍 Finding Information

### By Topic

| Topic | Document |
|-------|----------|
| Installation | [README - Quick Start](../README.md#quick-start) |
| Architecture | [ARCHITECTURE.md](ARCHITECTURE.md) |
| WebSocket API | [API.md](API.md), [gameserver-spec.yaml](websocket-protocol.yaml) |
| Configuration | [CONFIGURATION.md](CONFIGURATION.md) |
| Testing | [TESTING.md](TESTING.md) |
| Deployment | [DEPLOYMENT.md](DEPLOYMENT.md) |
| Troubleshooting | [TROUBLESHOOTING.md](TROUBLESHOOTING.md) |
| Contributing | [CONTRIBUTING.md](CONTRIBUTING.md) |
| Game Rules | [gameserver-spec.yaml](websocket-protocol.yaml) description |

### By Question

| Question | Answer |
|----------|--------|
| How do I run the server? | [README - Quick Start](../README.md#quick-start) |
| What's the architecture? | [ARCHITECTURE.md](ARCHITECTURE.md) |
| How do I connect a client? | [API.md - Connection Flow](API.md#connection-flow) |
| What are all the commands? | [API.md - Commands](API.md#client-commands-client--server) |
| How do I configure timeouts? | [CONFIGURATION.md - Timeouts](CONFIGURATION.md#connection-management) |
| How do I deploy to production? | [DEPLOYMENT.md](DEPLOYMENT.md) |
| Server won't start, help! | [TROUBLESHOOTING.md - Server Won't Start](TROUBLESHOOTING.md#1-server-wont-start) |
| How do I contribute? | [CONTRIBUTING.md](CONTRIBUTING.md) |
| How do I write tests? | [TESTING.md](TESTING.md) |
| What ports are used? | [CONFIGURATION.md - WebSocket](CONFIGURATION.md#websocket-configuration) |

## 📝 Documentation Standards

All documentation in this project follows these principles:

### 1. **Clarity Over Completeness**
Documentation should be clear and focused, not exhaustive. We prefer concise explanations with examples over verbose descriptions.

### 2. **Examples Are Essential**
Every concept should include practical examples. Code snippets, commands, and configurations make documentation actionable.

### 3. **Maintenance**
Documentation is updated alongside code changes. Outdated documentation is worse than no documentation.

### 4. **Avoid Duplication**
Information should live in one place. Use links to reference other documents rather than copying content.

### 5. **Target Audience**
Each document has a specific audience. Keep the reader in mind when writing.

## 🔄 Keeping Documentation Updated

When making changes:

### Code Changes Affecting...

| Change Type | Update This |
|-------------|-------------|
| API commands/events | [API.md](API.md) + [gameserver-spec.yaml](websocket-protocol.yaml) |
| Configuration properties | [CONFIGURATION.md](CONFIGURATION.md) |
| Architecture/design | [ARCHITECTURE.md](ARCHITECTURE.md) |
| Build/run process | [README.md](../README.md) |
| Testing approach | [TESTING.md](TESTING.md) |
| Common issues | [TROUBLESHOOTING.md](TROUBLESHOOTING.md) |

### Documentation Review Checklist

- [ ] Examples tested and working
- [ ] Links valid (no broken references)
- [ ] Code snippets properly formatted
- [ ] Consistent with code implementation
- [ ] Spelling and grammar checked
- [ ] Appropriate level of detail for audience

## 🆘 Documentation Help

### Documentation Issues

If you find:
- **Errors or inaccuracies**: Open an issue or submit a PR
- **Missing information**: Request it via issue or contribute
- **Unclear explanations**: Suggest improvements

### Contributing to Docs

Documentation contributions are welcome! See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

For documentation-only changes:
1. Fork the repository
2. Update the relevant `.md` file(s)
3. Submit a pull request with `[Docs]` prefix

## 📚 External Resources

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [WebSocket Protocol (RFC 6455)](https://tools.ietf.org/html/rfc6455)
- [AsyncAPI Specification](https://www.asyncapi.com/)
- [Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [Domain-Driven Design](https://martinfowler.com/bliki/DomainDrivenDesign.html)

---

**Last Updated**: January 2026  
**Documentation Version**: 1.0.0  
**Maintained By**: Project contributors

For questions or suggestions about documentation, please open an issue on GitHub.

