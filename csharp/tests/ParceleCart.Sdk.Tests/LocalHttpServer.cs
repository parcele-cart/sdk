using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using System.Net;
using System.Net.Sockets;
using System.Text;
using System.Threading.Tasks;

namespace ParceleCart.Sdk.Tests
{
    /// <summary>
    /// Servidor HTTP mínimo em 127.0.0.1 (porta livre), para testar o handler padrão do SDK
    /// de ponta a ponta sem sair da máquina. Uma requisição por conexão.
    /// </summary>
    internal sealed class LocalHttpServer : IDisposable
    {
        public sealed class Request
        {
            public string Method { get; set; }
            public string Path { get; set; }
            public string Body { get; set; }
        }

        private readonly TcpListener _listener;
        private readonly Func<Request, string> _respond;
        private readonly List<Request> _requests = new List<Request>();

        /// <param name="respond">Recebe a requisição e devolve a resposta HTTP crua (use <see cref="Response"/>).</param>
        public LocalHttpServer(Func<Request, string> respond)
        {
            _respond = respond;
            _listener = new TcpListener(IPAddress.Loopback, 0);
            _listener.Start();
            Port = ((IPEndPoint)_listener.LocalEndpoint).Port;
            Task.Run(AcceptLoop);
        }

        public int Port { get; }

        public string BaseUrl => $"http://127.0.0.1:{Port}";

        public IReadOnlyList<Request> Requests
        {
            get { lock (_requests) return _requests.ToList(); }
        }

        public static string Response(int status, string body = "", string extraHeaders = "")
        {
            var bytes = Encoding.UTF8.GetByteCount(body);
            return $"HTTP/1.1 {status} Status\r\nContent-Type: application/json\r\nContent-Length: {bytes}\r\nConnection: close\r\n{extraHeaders}\r\n{body}";
        }

        private async Task AcceptLoop()
        {
            while (true)
            {
                TcpClient client;
                try
                {
                    client = await _listener.AcceptTcpClientAsync().ConfigureAwait(false);
                }
                catch (Exception)
                {
                    return; // servidor parado
                }
                _ = Task.Run(() => Handle(client));
            }
        }

        private async Task Handle(TcpClient client)
        {
            using (client)
            using (var stream = client.GetStream())
            {
                var head = new StringBuilder();
                var one = new byte[1];
                while (!head.ToString().EndsWith("\r\n\r\n", StringComparison.Ordinal))
                {
                    if (await stream.ReadAsync(one, 0, 1).ConfigureAwait(false) == 0) return;
                    head.Append((char)one[0]);
                }
                var lines = head.ToString().Split(new[] { "\r\n" }, StringSplitOptions.None);
                var requestLine = lines[0].Split(' ');
                var lengthHeader = lines.FirstOrDefault(l => l.StartsWith("Content-Length:", StringComparison.OrdinalIgnoreCase));
                var length = lengthHeader == null ? 0 : int.Parse(lengthHeader.Substring("Content-Length:".Length).Trim());
                var body = new byte[length];
                var read = 0;
                while (read < length)
                {
                    var n = await stream.ReadAsync(body, read, length - read).ConfigureAwait(false);
                    if (n == 0) break;
                    read += n;
                }

                var request = new Request { Method = requestLine[0], Path = requestLine[1], Body = Encoding.UTF8.GetString(body, 0, read) };
                lock (_requests) _requests.Add(request);
                var response = Encoding.UTF8.GetBytes(_respond(request));
                await stream.WriteAsync(response, 0, response.Length).ConfigureAwait(false);
            }
        }

        public void Dispose()
        {
            _listener.Stop();
        }
    }
}
