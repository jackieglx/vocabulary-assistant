import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Link, useLocation, useNavigate, useSearchParams } from 'react-router-dom'
import { useState } from 'react'
import { ApiError } from '../../../shared/api/ApiError'
import { formatDate } from '../../../shared/lib/format'
import { reviewApi } from '../api/reviewApi'
import { reviewKeys } from '../api/reviewQueryKeys'
import type { ReviewRating, ReviewSession, SubmitReviewResponse } from '../types'
import { reviewStatusLabels } from '../types'

const ratingLabels: Record<ReviewRating, string> = { AGAIN: '不会', HARD: '困难', GOOD: '记得', EASY: '很简单' }
const ratings: ReviewRating[] = ['AGAIN', 'HARD', 'GOOD', 'EASY']

function ReviewError({ error, retry }: { error: unknown; retry(): void }) {
  const api = error instanceof ApiError ? error.response : undefined
  return <p role="alert">{api?.message ?? '请求失败，请稍后重试。'}{api?.requestId && <> <small>Request ID: {api.requestId}</small></>} <button onClick={retry}>重试</button></p>
}

export function ReviewPage() {
  const client = useQueryClient()
  const navigate = useNavigate()
  const [shown, setShown] = useState(false)
  const [lastSubmission, setLastSubmission] = useState<SubmitReviewResponse | null>(null)
  const [session, setSession] = useState<Omit<ReviewSession, 'completedAt' | 'remainingDueCount'>>({
    startedAt: new Date().toISOString(), reviewedCount: 0, againCount: 0, hardCount: 0, goodCount: 0, easyCount: 0, correctCount: 0, incorrectCount: 0,
  })
  const due = useQuery({ queryKey: reviewKeys.due(), queryFn: reviewApi.due })
  const mutation = useMutation({
    mutationFn: ({ id, rating }: { id: number; rating: ReviewRating }) => reviewApi.submit(id, rating),
    retry: false,
    onSuccess: response => {
      setSession(current => ({
        ...current,
        reviewedCount: current.reviewedCount + 1,
        againCount: current.againCount + (response.rating === 'AGAIN' ? 1 : 0),
        hardCount: current.hardCount + (response.rating === 'HARD' ? 1 : 0),
        goodCount: current.goodCount + (response.rating === 'GOOD' ? 1 : 0),
        easyCount: current.easyCount + (response.rating === 'EASY' ? 1 : 0),
        correctCount: current.correctCount + (response.rating === 'AGAIN' ? 0 : 1),
        incorrectCount: current.incorrectCount + (response.rating === 'AGAIN' ? 1 : 0),
      }))
      setLastSubmission(response)
      setShown(false)
      void client.invalidateQueries({ queryKey: reviewKeys.due() })
      void client.invalidateQueries({ queryKey: reviewKeys.dueCount() })
      void client.invalidateQueries({ queryKey: reviewKeys.stats() })
    },
  })

  if (due.isPending) return <section className="state" aria-busy="true">正在加载今日复习…</section>
  if (due.isError) return <section className="state error"><ReviewError error={due.error} retry={() => void due.refetch()} /></section>

  const item = due.data.content[0]
  if (!item) return <section className="state"><h1>今天的复习已经完成</h1><p>本次已复习 {session.reviewedCount} 项。</p>{lastSubmission && <p>最近一次提交的下次复习时间：{formatDate(lastSubmission.nextReviewAt)}</p>}<Link to="/">返回仪表盘</Link>{' '}<Link to="/vocabulary">查看词汇库</Link>{' '}<Link to="/review/history">查看复习历史</Link>{session.reviewedCount > 0 && <button onClick={() => navigate('/review/result', { state: { ...session, completedAt: new Date().toISOString(), remainingDueCount: 0 } })}>查看本次结果</button>}</section>

  return <section className="detail"><p>今日复习 · 剩余 {due.data.totalElements}</p>{lastSubmission && <p role="status">已记录，下次复习时间：{formatDate(lastSubmission.nextReviewAt)}</p>}<h1>{item.term} <span className="badge">{item.termType}</span></h1><p>{item.phonetic || '—'} · {reviewStatusLabels[item.reviewStatus]}</p>{shown ? <><dl><div><dt>中文释义</dt><dd>{item.meaningZh}</dd></div><div><dt>词性</dt><dd>{item.partOfSpeech || '—'}</dd></div><div><dt>英文例句</dt><dd>{item.exampleEn || '—'}</dd></div><div><dt>中文例句</dt><dd>{item.exampleZh || '—'}</dd></div><div><dt>熟悉度</dt><dd>{item.familiarityLevel} / 5</dd></div><div><dt>连续答对次数</dt><dd>{item.consecutiveCorrectCount}</dd></div></dl><div className="actions">{ratings.map(rating => <button key={rating} disabled={mutation.isPending} onClick={() => mutation.mutate({ id: item.id, rating })}>{ratingLabels[rating]}</button>)}</div>{mutation.isError && <ReviewError error={mutation.error} retry={() => mutation.reset()} />}</> : <button onClick={() => setShown(true)}>查看答案</button>}</section>
}

export function ReviewResultPage() {
  const session = useLocation().state as ReviewSession | undefined
  if (!session) return <section className="state"><h1>本次复习记录已不可恢复</h1><Link to="/">返回仪表盘</Link>{' '}<Link to="/review">返回今日复习</Link>{' '}<Link to="/review/history">查看复习历史</Link></section>
  const accuracy = session.reviewedCount ? Math.round(session.correctCount / session.reviewedCount * 100) : 0
  return <section className="panel"><h1>本次复习完成</h1><dl><div><dt>已复习</dt><dd>{session.reviewedCount}</dd></div><div><dt>不会</dt><dd>{session.againCount}</dd></div><div><dt>困难</dt><dd>{session.hardCount}</dd></div><div><dt>记得</dt><dd>{session.goodCount}</dd></div><div><dt>很简单</dt><dd>{session.easyCount}</dd></div><div><dt>正确</dt><dd>{session.correctCount}</dd></div><div><dt>错误</dt><dd>{session.incorrectCount}</dd></div><div><dt>正确率</dt><dd>{accuracy}%</dd></div><div><dt>剩余待复习</dt><dd>{session.remainingDueCount}</dd></div><div><dt>开始时间</dt><dd>{formatDate(session.startedAt)}</dd></div><div><dt>完成时间</dt><dd>{formatDate(session.completedAt)}</dd></div></dl><Link to="/review">继续复习</Link>{' '}<Link to="/review/history">查看历史</Link></section>
}

export function ReviewHistoryPage() {
  const [params, setParams] = useSearchParams()
  const page = params.get('page') ?? '0'
  const size = params.get('size') ?? '20'
  const sort = params.get('sort') ?? 'reviewedAt,desc'
  const rating = params.get('rating') ?? ''
  const query = new URLSearchParams({ page, size, sort })
  if (rating) query.set('rating', rating)
  const data = useQuery({ queryKey: reviewKeys.history(query.toString()), queryFn: () => reviewApi.history(query.toString()) })
  const updateParams = (next: URLSearchParams) => setParams(next)

  if (data.isPending) return <section className="state" aria-busy="true">正在加载历史…</section>
  if (data.isError) return <section className="state error"><ReviewError error={data.error} retry={() => void data.refetch()} /></section>

  return <section className="panel"><h1>复习历史</h1><label>评分 <select value={rating} onChange={event => { const next = new URLSearchParams(query); if (event.target.value) next.set('rating', event.target.value); else next.delete('rating'); next.set('page', '0'); updateParams(next) }}><option value="">ALL</option>{ratings.map(value => <option key={value} value={value}>{value}</option>)}</select></label>{data.data.content.length === 0 ? <p>暂无复习记录。</p> : <ul className="history-list">{data.data.content.map(item => <li key={item.id}><Link to={`/vocabulary/${item.vocabularyItemId}`}>{item.term}</Link> <span className="badge">{item.termType}</span><p>{item.rating} · {item.previousStatus} → {item.newStatus}</p><p>熟悉度：{item.previousFamiliarityLevel} → {item.newFamiliarityLevel}；连续答对：{item.previousConsecutiveCorrectCount} → {item.newConsecutiveCorrectCount}</p><p>复习时间：{formatDate(item.reviewedAt)}；下次复习：{formatDate(item.nextReviewAt)}</p></li>)}</ul>}<div className="pagination"><button disabled={data.data.page === 0} onClick={() => { const next = new URLSearchParams(query); next.set('page', String(data.data.page - 1)); updateParams(next) }}>上一页</button><span>第 {data.data.page + 1} / {Math.max(data.data.totalPages, 1)} 页</span><button disabled={data.data.page + 1 >= data.data.totalPages} onClick={() => { const next = new URLSearchParams(query); next.set('page', String(data.data.page + 1)); updateParams(next) }}>下一页</button></div></section>
}
