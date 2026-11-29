# Best Practices

Follow these practices when building plugins on top of MaeveExpress.

## Dependency management

- Use `depend` when MaeveExpress is mandatory.
- Use `softdepend` only when a real fallback path exists.
- Add `maeve-express-api` using Gradle `compileOnly` or Maven `provided` when importing API types.
- Keep the MaeveExpress runtime plugin installed on the server.
- Do not shade or bundle a second copy of the API into consumer plugins.
- Remember that the compile-time artifact and `plugin.yml` runtime dependency serve different purposes.

## API usage

- Import only documented public API packages.
- Avoid implementation classes and internal plugin packages.
- Resolve `MaeveExpressAPI` during `onEnable()`, not in static initializers.
- Check the specific service or optional integration capability before use.
- Handle an unavailable service with a clear startup error or genuine fallback.
- Treat API method behavior and thread requirements as defined by the API Reference.

## Lifecycle and resources

- Initialize integrations after Paper has loaded dependencies.
- Close database pools created by the consumer plugin in its `onDisable()`.
- Cancel consumer-owned tasks and unregister consumer-owned listeners during shutdown.
- Do not retain service references across provider shutdown/reload.
- Never attempt to manage MaeveExpress's lifecycle from a consumer plugin.

## Thread safety and performance

- Do not perform blocking database, file, or network operations on the Paper main thread.
- `DatabaseConnection.update/query/transaction` are asynchronous; `getConnection()` is synchronous and may block.
- Return to the main thread before manipulating Bukkit objects that are not safe asynchronously.
- GUI click/drag callbacks execute on the event thread. Keep them short.
- Avoid creating unnecessary pools, executors, or repeating tasks.

## Configuration and security

- Validate configuration values before use.
- Do not log passwords, tokens, or database credentials.
- Use parameterized database queries.
- Check permissions on the server side before protected operations.
- Treat text-length checks as validation only; they do not sanitize input.
- Only deserialize item payloads from trusted storage.
- Use rate limiting alongside, not instead of, permission checks and validation.

## Compatibility and maintenance

- Compile against the Paper API version documented by the release.
- Document the MaeveExpress version or capability your plugin expects.
- Test startup with MaeveExpress missing, disabled, and present.
- Test optional integration logic both with and without its third-party plugin.
- Prefer capability checks over assumptions based on version strings.
- Keep error messages actionable and avoid exposing secrets.
