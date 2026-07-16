import { useEffect, useRef } from 'react'
export function ConfirmDialog({ open, title, children, busy, onCancel, onConfirm }: { open: boolean; title: string; children: React.ReactNode; busy: boolean; onCancel(): void; onConfirm(): void }) {
  const cancel = useRef<HTMLButtonElement>(null)
  useEffect(() => { if (open) cancel.current?.focus() }, [open])
  if (!open) return null
  return <div className="dialog-backdrop" role="presentation"><section className="dialog" role="dialog" aria-modal="true" aria-labelledby="dialog-title"><h2 id="dialog-title">{title}</h2><p>{children}</p><div className="actions"><button ref={cancel} type="button" onClick={onCancel} disabled={busy}>取消</button><button type="button" className="danger" onClick={onConfirm} disabled={busy}>{busy ? '正在删除…' : '永久删除'}</button></div></section></div>
}
