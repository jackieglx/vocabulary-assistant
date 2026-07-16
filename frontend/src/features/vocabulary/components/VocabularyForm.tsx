import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import type { CreateVocabularyRequest, UpdateVocabularyRequest, VocabularyItem } from '../types'
import { ApiError } from '../../../shared/api/ApiError'

const createSchema = z.object({ term: z.string().trim().min(1, '请输入词汇').max(255), termType: z.enum(['WORD', 'PHRASE']), phonetic: z.string().max(255), partOfSpeech: z.string().max(100), meaningZh: z.string().trim().min(1, '请输入中文释义'), exampleEn: z.string(), exampleZh: z.string() })
type CreateValues = z.input<typeof createSchema>
type EditValues = Omit<CreateValues, 'term' | 'termType'>

function Field({ label, error, children }: { label: string; error?: string; children: React.ReactNode }) { return <label className="field"><span>{label}</span>{children}{error && <small role="alert">{error}</small>}</label> }
function applyServerErrors(error: unknown, setError: ReturnType<typeof useForm<CreateValues>>['setError']) { if (error instanceof ApiError) error.response.fieldErrors?.forEach(({ field, message }) => setError(field as keyof CreateValues, { message })) }
function nullable(value: string) { return value.trim() || null }
function createRequest(values: CreateValues): CreateVocabularyRequest { return { ...values, phonetic: nullable(values.phonetic), partOfSpeech: nullable(values.partOfSpeech), exampleEn: nullable(values.exampleEn), exampleZh: nullable(values.exampleZh) } }
function updateRequest(values: EditValues): UpdateVocabularyRequest { return { ...values, phonetic: nullable(values.phonetic), partOfSpeech: nullable(values.partOfSpeech), exampleEn: nullable(values.exampleEn), exampleZh: nullable(values.exampleZh) } }

export function CreateVocabularyForm({ onSubmit }: { onSubmit(values: CreateVocabularyRequest): Promise<VocabularyItem> }) {
  const { register, handleSubmit, formState: { errors, isSubmitting }, setError } = useForm<CreateValues>({ resolver: zodResolver(createSchema), defaultValues: { termType: 'WORD', term: '', phonetic: '', partOfSpeech: '', meaningZh: '', exampleEn: '', exampleZh: '' } })
  const submit = handleSubmit(async values => { try { await onSubmit(createRequest(createSchema.parse(values))) } catch (error) { applyServerErrors(error, setError); setError('root', { message: error instanceof ApiError ? error.message : '无法保存词条' }) } })
  return <form onSubmit={submit} noValidate><p className="notice">提交已存在的词条会执行 upsert：后端会增加 queryCount，而不会创建重复记录。</p><Field label="词汇 / 词组" error={errors.term?.message}><input {...register('term')} aria-invalid={!!errors.term} /></Field><Field label="类型" error={errors.termType?.message}><select {...register('termType')}><option value="WORD">WORD</option><option value="PHRASE">PHRASE</option></select></Field><Field label="音标"><input {...register('phonetic')} /></Field><Field label="词性"><input {...register('partOfSpeech')} /></Field><Field label="中文释义" error={errors.meaningZh?.message}><textarea {...register('meaningZh')} aria-invalid={!!errors.meaningZh} /></Field><Field label="英文例句"><textarea {...register('exampleEn')} /></Field><Field label="中文例句"><textarea {...register('exampleZh')} /></Field>{errors.root && <p className="form-error" role="alert">{errors.root.message}</p>}<button type="submit" disabled={isSubmitting}>{isSubmitting ? '正在保存…' : '创建并记录查询'}</button></form>
}

export function EditVocabularyForm({ item, onSubmit }: { item: VocabularyItem; onSubmit(values: UpdateVocabularyRequest): Promise<VocabularyItem> }) {
  const schema = createSchema.omit({ term: true, termType: true })
  const { register, handleSubmit, formState: { errors, isSubmitting }, setError } = useForm<EditValues>({ resolver: zodResolver(schema), defaultValues: { phonetic: item.phonetic ?? '', partOfSpeech: item.partOfSpeech ?? '', meaningZh: item.meaningZh, exampleEn: item.exampleEn ?? '', exampleZh: item.exampleZh ?? '' } })
  const submit = handleSubmit(async values => { try { await onSubmit(updateRequest(schema.parse(values))) } catch (error) { applyServerErrors(error, setError as ReturnType<typeof useForm<CreateValues>>['setError']); setError('root', { message: error instanceof ApiError ? error.message : '无法更新词条' }) } })
  return <form onSubmit={submit} noValidate><p className="notice">编辑不会增加 queryCount，也不会修改归一化词汇或查询时间。</p><Field label="音标"><input {...register('phonetic')} /></Field><Field label="词性"><input {...register('partOfSpeech')} /></Field><Field label="中文释义" error={errors.meaningZh?.message}><textarea {...register('meaningZh')} /></Field><Field label="英文例句"><textarea {...register('exampleEn')} /></Field><Field label="中文例句"><textarea {...register('exampleZh')} /></Field>{errors.root && <p className="form-error" role="alert">{errors.root.message}</p>}<button type="submit" disabled={isSubmitting}>{isSubmitting ? '正在保存…' : '保存修改'}</button></form>
}
