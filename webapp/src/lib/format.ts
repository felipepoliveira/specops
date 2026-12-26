import type { UtcDateTime } from "@/lib/api"

const dateTimeFormat = new Intl.DateTimeFormat("pt-BR", {
  dateStyle: "short",
  timeStyle: "short",
})

const dateFormat = new Intl.DateTimeFormat("pt-BR", { dateStyle: "short" })

/** "22/12/2026, 14:30" no fuso do navegador. */
export function formatDateTime(value: UtcDateTime): string {
  return dateTimeFormat.format(new Date(value))
}

/** "22/12/2026" no fuso do navegador. */
export function formatDate(value: UtcDateTime): string {
  return dateFormat.format(new Date(value))
}

/** true se a data já passou. */
export function isPast(value: UtcDateTime): boolean {
  return new Date(value).getTime() < Date.now()
}
