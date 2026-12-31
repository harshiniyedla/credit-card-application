import { LoaderCircle } from 'lucide-react'

export function LoadingScreen() {
  return (
    <div role="status" className="grid min-h-[60vh] place-items-center text-royal">
      <LoaderCircle className="size-9 animate-spin" aria-hidden />
      <span className="sr-only">Loading</span>
    </div>
  )
}
