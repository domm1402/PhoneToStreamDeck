using System.Diagnostics;
using System.Net;
using System.Net.WebSockets;
using System.Text;
using System.Text.Json;
using System.Windows.Forms;

namespace PhoneToStreamDeck.Host;

internal static class Program
{
    [STAThread]
    private static void Main()
    {
        ApplicationConfiguration.Initialize();
        Application.Run(new HostWindow());
    }
}

internal sealed class HostWindow : Form
{
    private readonly ListBox devices = new() { Dock = DockStyle.Fill };
    private readonly Label status = new() { Dock = DockStyle.Bottom, Height = 28, Text = "Listening on port 8765" };
    private readonly HttpListener listener = new();
    private readonly CancellationTokenSource stop = new();

    public HostWindow()
    {
        Text = "PhoneToStreamDeck";
        Width = 520;
        Height = 360;
        Controls.Add(devices);
        Controls.Add(status);
        listener.Prefixes.Add("http://+:8765/");
        Shown += async (_, _) => await StartServer();
        FormClosing += (_, _) => { stop.Cancel(); listener.Close(); };
    }

    private async Task StartServer()
    {
        try
        {
            listener.Start();
            _ = AcceptLoop();
        }
        catch (HttpListenerException ex)
        {
            status.Text = $"Could not listen: {ex.Message}. Check Windows Firewall/URL permissions.";
        }
    }

    private async Task AcceptLoop()
    {
        while (!stop.IsCancellationRequested && listener.IsListening)
        {
            HttpListenerContext context;
            try { context = await listener.GetContextAsync(); }
            catch { break; }

            if (!context.Request.IsWebSocketRequest)
            {
                context.Response.StatusCode = 400;
                context.Response.Close();
                continue;
            }

            _ = HandlePhone(context);
        }
    }

    private async Task HandlePhone(HttpListenerContext context)
    {
        WebSocket socket;
        try { socket = (await context.AcceptWebSocketAsync(null)).WebSocket; }
        catch { return; }

        var endpoint = context.Request.RemoteEndPoint?.Address.ToString() ?? "Unknown device";
        Ui(() => devices.Items.Add($"{endpoint} — connected"));
        var buffer = new byte[4096];
        try
        {
            while (socket.State == WebSocketState.Open && !stop.IsCancellationRequested)
            {
                var result = await socket.ReceiveAsync(buffer, stop.Token);
                if (result.MessageType == WebSocketMessageType.Close) break;
                if (result.MessageType != WebSocketMessageType.Text || !result.EndOfMessage) continue;
                var json = Encoding.UTF8.GetString(buffer, 0, result.Count);
                HandleAction(json);
            }
        }
        catch { /* Connection ended. */ }
        finally
        {
            Ui(() => devices.Items.Add($"{endpoint} — disconnected"));
            socket.Dispose();
        }
    }

    private void HandleAction(string json)
    {
        try
        {
            using var doc = JsonDocument.Parse(json);
            if (doc.RootElement.GetProperty("type").GetString() != "press") return;
            var id = doc.RootElement.GetProperty("actionId").GetString();
            var target = id switch
            {
                "notepad" => "notepad.exe",
                "calculator" => "calc.exe",
                "explorer" => "explorer.exe",
                "browser" => "https://www.google.com",
                "paint" => "mspaint.exe",
                "settings" => "ms-settings:",
                _ => null
            };
            if (target is null) return;
            Process.Start(new ProcessStartInfo(target) { UseShellExecute = true });
        }
        catch { /* Ignore malformed or unsupported messages. */ }
    }

    private void Ui(Action action)
    {
        if (IsDisposed) return;
        if (InvokeRequired) BeginInvoke(action);
        else action();
    }
}
