import { clsx, type ClassValue } from 'clsx'
import { twMerge } from 'tailwind-merge'

/** Joins Tailwind class names. When two disagree, the last one wins. */
export function cn(...classes: ClassValue[]) {
  return twMerge(clsx(classes))
}
