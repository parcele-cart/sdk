using System;
using System.Threading;
using System.Threading.Tasks;

namespace ParceleCart.Sdk.Internal
{
    /// <summary>
    /// Versões síncronas para código legado (WinForms, VB.NET).
    /// <para>
    /// Todo <c>await</c> do SDK usa <c>ConfigureAwait(false)</c>. Além disso, se houver um
    /// <see cref="SynchronizationContext"/> (thread de tela), a chamada roda no pool de threads,
    /// para não travar mesmo que um <c>HttpMessageHandler</c> injetado não use
    /// <c>ConfigureAwait(false)</c>. O erro sobe como a exceção original (não <c>AggregateException</c>).
    /// </para>
    /// </summary>
    internal static class Sync
    {
        private static bool NeedsThreadPool =>
            SynchronizationContext.Current != null || TaskScheduler.Current != TaskScheduler.Default;

        public static T Run<T>(Func<Task<T>> action)
        {
            var task = NeedsThreadPool ? Task.Run(action) : action();
            return task.GetAwaiter().GetResult();
        }

        public static void Run(Func<Task> action)
        {
            var task = NeedsThreadPool ? Task.Run(action) : action();
            task.GetAwaiter().GetResult();
        }
    }

    internal static class TaskExtensions
    {
        /// <summary>Espera a tarefa, mas desiste se o <paramref name="cancellationToken"/> for cancelado.</summary>
        public static async Task<T> WithCancellation<T>(this Task<T> task, CancellationToken cancellationToken)
        {
            if (!cancellationToken.CanBeCanceled || task.IsCompleted) return await task.ConfigureAwait(false);

            var cancelled = new TaskCompletionSource<bool>(TaskCreationOptions.RunContinuationsAsynchronously);
            using (cancellationToken.Register(state => ((TaskCompletionSource<bool>)state).TrySetResult(true), cancelled))
            {
                var first = await Task.WhenAny(task, cancelled.Task).ConfigureAwait(false);
                if (first != task) throw new OperationCanceledException(cancellationToken);
            }
            return await task.ConfigureAwait(false);
        }
    }
}
