"""Forward emulator HTTPS connections to Pages using the runner's DNS. No TLS termination."""
import asyncio


async def relay(reader, writer):
    try:
        while data := await reader.read(65536):
            writer.write(data)
            await writer.drain()
    finally:
        writer.close()


async def handle(reader, writer):
    line = await reader.readline()
    if not line.startswith(b"CONNECT severingbaton12.github.io:443 "):
        writer.close()
        return
    await reader.readuntil(b"\r\n\r\n")
    server, target = await asyncio.open_connection("severingbaton12.github.io", 443)
    writer.write(b"HTTP/1.1 200 Connection established\r\n\r\n")
    await asyncio.gather(relay(reader, target), relay(server, writer))


async def main():
    async with await asyncio.start_server(handle, "127.0.0.1", 19191) as proxy:
        await proxy.serve_forever()


asyncio.run(main())
