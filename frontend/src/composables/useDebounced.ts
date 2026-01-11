export function useDebounced<T extends (...args: any[]) => any>(fn: T, waitMs = 300) {
  let t: number | undefined
  return (...args: Parameters<T>) => {
    if (t) window.clearTimeout(t)
    t = window.setTimeout(() => fn(...args), waitMs)
  }
}
