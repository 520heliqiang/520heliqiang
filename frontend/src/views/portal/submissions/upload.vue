<template>
  <div class="submissions-page">
    <div class="steps-card form-steps-card">
      <div class="steps-bar">
        <div
          v-for="stepItem in stepItems"
          :key="stepItem.step"
          class="step-item"
          :class="{ clickable: canOpenStep(stepItem.step) }"
          @click="openStep(stepItem.step)"
        >
          <div class="step-dot" :class="{ now: currentStep === stepItem.step, done: currentStep > stepItem.step }">
            <span v-if="currentStep > stepItem.step">✓</span>
            <span v-else>{{ stepItem.step }}</span>
          </div>
          <div class="step-label" :class="{ now: currentStep === stepItem.step }">{{ stepItem.label }}</div>
          <div class="step-sub">{{ stepSubText(stepItem.step) }}</div>
          <div v-if="stepItem.step < stepItems.length" class="step-line" :class="{ done: currentStep > stepItem.step }"></div>
        </div>
      </div>
    </div>

    <template v-if="currentStep === 1">
      <div class="form-card submission-upload-card">
        <div class="card-hd">
          <div class="hd-icon">📝</div>
          <div>
            <div class="hd-title">填写基本信息</div>
            <div class="hd-desc">请如实填写剧本信息，平台将根据填写内容进行审核</div>
          </div>
        </div>

        <div v-if="isReadonlyForm" class="readonly-tip">当前为已完成流程查看模式，仅可查看，不能编辑</div>
        <div class="form-body" :class="{ 'readonly-panel': isReadonlyForm }">
          <div class="s-hd">剧本基本信息</div>

          <div class="fr">
            <div class="fr-lbl"><span class="req">*</span> 剧本名称</div>
            <div class="fr-val">
              <div class="inp-box">
                <input v-model.trim="form.scriptName" class="fr-input" maxlength="30" :disabled="isReadonlyForm" placeholder="请输入剧本名称（审核通过后不支持修改）" />
                <span class="inp-cnt">{{ form.scriptName.length }}/30</span>
              </div>
            </div>
          </div>

          <div class="fr">
            <div class="fr-lbl"><span class="req">*</span> 投稿篇幅</div>
            <div class="fr-val">
              <div class="fr-radio-group">
                <label v-for="item in submissionLengthOptions" :key="item.value" class="fr-radio" :class="{ active: form.submissionLength === item.value }">
                  <input v-model="form.submissionLength" type="radio" :value="item.value" :disabled="isReadonlyForm" />
                  <span>{{ item.label }}</span>
                </label>
              </div>
            </div>
          </div>

          <div class="fr">
            <div class="fr-lbl"><span class="req">*</span> 作品类型</div>
            <div class="fr-val">
              <div class="fr-radio-group">
                <label v-for="item in workTypeOptions" :key="item.value" class="fr-radio" :class="{ active: form.workType === item.value }">
                  <input v-model="form.workType" type="radio" :value="item.value" :disabled="isReadonlyForm" />
                  <span>{{ item.label }}</span>
                </label>
              </div>
            </div>
          </div>

          <div class="fr">
            <div class="fr-lbl"><span class="req">*</span> 剧本类型</div>
            <div class="fr-val">
              <div class="fr-radio-group">
                <label v-for="item in scriptTypeOptions" :key="item.value" class="fr-radio" :class="{ active: form.scriptType === item.value }">
                  <input v-model="form.scriptType" type="radio" :value="item.value" :disabled="isReadonlyForm" />
                  <span>{{ item.label }}</span>
                </label>
              </div>
            </div>
          </div>

          <div class="fr">
            <div class="fr-lbl"><span class="req">*</span> 授权方式</div>
            <div class="fr-val">
              <div class="fr-radio-group">
                <label v-for="item in authModeOptions" :key="item.value" class="fr-radio" :class="{ active: form.authMode === item.value }">
                  <input v-model="form.authMode" type="radio" :value="item.value" :disabled="isReadonlyForm" />
                  <span>{{ item.label }}</span>
                </label>
              </div>
            </div>
          </div>

          <div class="fr">
            <div class="fr-lbl"><span class="req">*</span> 剧本总字数</div>
            <div class="fr-val">
              <div class="inp-box" style="max-width:420px">
                <input v-model.number="form.scriptWordCount" class="fr-input" type="number" min="1" :disabled="isReadonlyForm" placeholder="请输入剧本总字数" />
                <span class="inp-unit">字</span>
              </div>
            </div>
          </div>

          <div class="fr" style="align-items:flex-start">
            <div class="fr-lbl" style="padding-top:10px"><span class="req">*</span> 剧本简介</div>
            <div class="fr-val">
              <div class="ta-box">
                <textarea v-model.trim="form.scriptIntro" class="fr-textarea" maxlength="300" rows="5" :disabled="isReadonlyForm" placeholder="请简要介绍剧本内容、核心冲突与看点（100~300字）"></textarea>
                <div class="ta-cnt">{{ form.scriptIntro.length }}/300</div>
              </div>
            </div>
          </div>

          <div class="fr">
            <div class="fr-lbl"><span class="req">*</span> 总集数</div>
            <div class="fr-val">
              <div class="inp-box" style="max-width:420px">
                <input v-model.number="form.totalEpisodes" class="fr-input" type="number" min="1" :disabled="isReadonlyForm" placeholder="请输入总集数" />
                <span class="inp-unit">集</span>
              </div>
            </div>
          </div>

          <div class="fr">
            <div class="fr-lbl"><span class="req">*</span> 男女频</div>
            <div class="fr-val">
              <div class="fr-radio-group">
                <label v-for="item in genderOptions" :key="item.value" class="fr-radio" :class="{ active: form.genderTarget === item.value }">
                  <input v-model="form.genderTarget" type="radio" :value="item.value" :disabled="isReadonlyForm" />
                  <span>{{ item.label }}</span>
                </label>
              </div>
            </div>
          </div>

          <div class="fr">
            <div class="fr-lbl"><span class="req">*</span> 题材类型</div>
            <div class="fr-val">
              <a-select v-model="selectedThemeParentId" class="form-select category-select" :disabled="isReadonlyForm" placeholder="请选择一级分类">
                <a-option v-for="item in categoryOptions" :key="item.id" :value="item.id">{{ item.tagName }}</a-option>
              </a-select>
              <a-select v-model="form.themeType" class="form-select category-select" :disabled="isReadonlyForm || !selectedThemeParentId" placeholder="请选择二级分类">
                <a-option v-for="item in themeChildOptions" :key="item.id" :value="item.id">{{ item.tagName }}</a-option>
              </a-select>
            </div>
          </div>

          <div class="s-hd" style="margin-top:28px;padding-top:24px;border-top:1px solid #f0f0f0">作者信息</div>

          <div class="fr">
            <div class="fr-lbl"><span class="req">*</span> 作者姓名</div>
            <div class="fr-val">
              <div class="inp-box" style="max-width:420px">
                <input v-model.trim="form.authorName" class="fr-input" maxlength="50" :disabled="isReadonlyForm" placeholder="请输入作者真实姓名" />
              </div>
            </div>
          </div>

          <div class="fr">
            <div class="fr-lbl"><span class="req">*</span> 作者笔名</div>
            <div class="fr-val">
              <div class="inp-box" style="max-width:420px">
                <input v-model.trim="form.authorPenName" class="fr-input" maxlength="50" :disabled="isReadonlyForm" placeholder="请输入笔名" />
              </div>
            </div>
          </div>

          <div class="fr">
            <div class="fr-lbl"><span class="req">*</span> 作者身份证号</div>
            <div class="fr-val">
              <div class="inp-box" style="max-width:420px">
                <input v-model.trim="form.authorIdNumber" class="fr-input id-input" maxlength="18" :disabled="isReadonlyForm" placeholder="请输入18位身份证号码" />
              </div>
            </div>
          </div>

          <div class="s-hd" style="margin-top:28px;padding-top:24px;border-top:1px solid #f0f0f0">合同信息</div>

          <div class="fr" style="align-items:flex-start">
            <div class="fr-lbl" style="padding-top:10px"><span class="req">*</span> 合同类型</div>
            <div class="fr-val">
              <a-select v-model="form.authType" class="form-select" :style="{ maxWidth: '420px' }" :disabled="isReadonlyForm" placeholder="请选择合同类型">
                <a-option v-for="item in authTypeOptions" :key="item.value" :value="item.value">{{ item.label }}</a-option>
              </a-select>
              <div class="fr-hint">请选择与本剧本匹配的合同类型，提交后将不可修改，如需变更请联系平台客服。</div>
            </div>
          </div>

          <div class="fr">
            <div class="fr-lbl"><span class="req">*</span> 授权性质</div>
            <div class="fr-val">
              <a-select v-model="form.authNature" class="form-select" :style="{ maxWidth: '420px' }" :disabled="isReadonlyForm" placeholder="请选择">
                <a-option v-for="item in authNatureOptions" :key="item.value" :value="item.value">{{ item.label }}</a-option>
              </a-select>
            </div>
          </div>

          <div class="fr">
            <div class="fr-lbl"><span class="req">*</span> 转授权权利</div>
            <div class="fr-val">
              <a-select v-model="form.subLicenseRight" class="form-select" :style="{ maxWidth: '420px' }" :disabled="isReadonlyForm" placeholder="请选择">
                <a-option v-for="item in subLicenseRightOptions" :key="item.value" :value="item.value">{{ item.label }}</a-option>
              </a-select>
            </div>
          </div>

          <div class="fr">
            <div class="fr-lbl"><span class="req">*</span> 维权权利</div>
            <div class="fr-val">
              <a-select v-model="form.rightsProtection" class="form-select" :style="{ maxWidth: '420px' }" :disabled="isReadonlyForm" placeholder="请选择">
                <a-option v-for="item in rightsProtectionOptions" :key="item.value" :value="item.value">{{ item.label }}</a-option>
              </a-select>
            </div>
          </div>

          <div class="s-hd file-section-hd">上传剧本文件</div>
          <div class="file-section-desc">请上传完整剧本，支持 PDF / Word / TXT 格式，单文件 ≤ 20MB</div>

          <div
            class="drop-zone script-drop-zone"
            :class="{ disabled: isReadonlyForm }"
            role="button"
            tabindex="0"
            @click="triggerMainUpload"
            @keydown.enter.prevent="triggerMainUpload"
            @keydown.space.prevent="triggerMainUpload"
          >
            <div class="drop-icon">📄</div>
            <template v-if="mainFile">
              <div class="drop-text">{{ mainFile.displayName || mainFile.fileName }}</div>
              <div class="drop-sub">当前使用版本 · {{ formatFileSize(mainFile.fileSize) }} · 点击重新上传</div>
            </template>
            <template v-else>
              <div class="drop-text">点击上传剧本文件</div>
              <div class="drop-sub">支持 PDF / Word / TXT，单文件 ≤ 20MB</div>
            </template>
          </div>

          <input ref="mainInputRef" type="file" class="hidden-input" accept=".pdf,.doc,.docx,.txt,application/pdf,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document,text/plain" @change="onMainSelected" />

          <div class="ep-bar">
            <div class="ep-bar-title">已上传文件</div>
          </div>
          <div v-if="!displayFiles.length" class="no-episodes">暂无已上传文件</div>
          <div v-else class="script-file-list">
            <div class="ep-head script-file-head">
              <div>文件信息</div><div>大小</div><div>版本</div><div>使用状态</div><div>状态</div><div>操作</div>
            </div>
            <div v-for="file in displayFiles" :key="file.uid" class="ep-row script-file-row">
              <div class="ep-name">{{ file.displayName || file.fileName }}</div>
              <div class="ep-size">{{ formatFileSize(file.fileSize) }}</div>
              <div class="ep-size">版本{{ file.versionNo || currentMainVersion }}</div>
              <div class="ep-size">{{ file.isCurrent === 1 ? '当前使用' : '历史版本' }}</div>
              <div><span class="ep-status success">上传成功</span></div>
              <div class="action-wrap">
                <button class="link-btn" @click="previewFile(file.fileUrl)">查看</button>
              </div>
            </div>
          </div>

          <div v-if="detailInfo && !editable" class="summary-block script-summary-block">
            <div class="summary-item"><span>剧本ID</span><strong>{{ detailInfo.scriptCode || '未生成' }}</strong></div>
            <div class="summary-item"><span>审核状态</span><strong>{{ detailInfo.auditStatusText }}</strong></div>
            <div class="summary-item"><span>签约状态</span><strong>{{ detailInfo.signStatusText }}</strong></div>
            <div class="summary-item"><span>投递时间</span><strong>{{ formatDateTime(detailInfo.createTime) }}</strong></div>
          </div>

        </div>

        <div class="form-footer">
          <template v-if="isHistoryStep">
            <button class="btn-default" @click="backToList">返回列表</button>
            <div class="footer-right">
              <button class="btn-primary" @click="backToCurrentStep">返回当前流程</button>
            </div>
          </template>
          <template v-else>
            <button class="btn-default" @click="backToList">{{ editable ? '取消' : '返回列表' }}</button>
            <div v-if="editable" class="footer-right">
              <button class="btn-outline" :disabled="savingDraft" @click="handleSaveDraft">{{ savingDraft ? '保存中…' : '保存草稿' }}</button>
              <button class="btn-primary" :disabled="submitting" @click="handleSubmit">{{ submitting ? '提交中…' : '提交剧本' }}</button>
            </div>
          </template>
        </div>
      </div>
    </template>

    <template v-else-if="currentStep === 2">
      <div class="success-card">
        <div class="success-icon">✅</div>
        <div class="success-title">剧本提交成功！</div>
        <div class="success-desc">
          您的剧本已成功投递，平台将在 5 个工作日内完成审核。<br />
          剧本正在审核中...
        </div>
        <div class="success-meta">
          <div>剧本名称：<strong>{{ successDisplay.scriptName }}</strong></div>
          <div>总集数：<strong>{{ successDisplay.totalEpisodes }}</strong></div>
          <div>提交时间：<strong>{{ successDisplay.submitTime }}</strong></div>
          <div>当前状态：<strong>{{ successDisplay.statusText }}</strong></div>
        </div>
        <div class="success-btns">
          <template v-if="isHistoryStep">
            <button class="btn-default" @click="backToList">返回剧本列表</button>
            <button class="btn-primary" @click="backToCurrentStep">返回当前流程</button>
          </template>
          <template v-else>
            <button class="btn-default" @click="backToList">返回剧本列表</button>
            <button class="btn-primary" @click="startCreate">继续投递剧本</button>
          </template>
        </div>
      </div>
    </template>

    <template v-else-if="currentStep === 3">
      <div class="flow-card">
        <div class="flow-card-hd">
          <div>
            <div class="flow-card-title">内容审核</div>
            <div class="flow-card-desc">平台对您投递的剧本进行审核，结果将通过站内消息通知您</div>
          </div>
        </div>

        <div class="script-overview-card">
          <div class="script-overview-icon">📖</div>
          <div class="script-overview-main">
            <div class="script-overview-title">{{ form.scriptName || '未命名剧本' }}</div>
            <div class="script-overview-meta">
              剧本ID：{{ detailInfo?.scriptCode || '未生成' }} · {{ form.totalEpisodes || '—' }}集 · {{ themeLabel }}
            </div>
            <div class="script-overview-tags">
              <span class="overview-tag purple">{{ genderLabel }}</span>
              <span class="overview-tag purple">{{ themeLabel }}</span>
              <span class="overview-tag blue">{{ workTypeLabel }}</span>
              <span class="overview-tag blue">{{ scriptTypeLabel }}</span>
              <span class="overview-tag blue">{{ authModeLabel }}</span>
              <span class="overview-tag blue">{{ authTypeLabel }}</span>
              <span class="overview-tag blue">{{ authNatureLabel }}</span>
            </div>
          </div>
          <div class="script-overview-side">
            <div class="script-overview-side-label">投递时间</div>
          <div class="script-overview-side-value">{{ formatDateTime(detailInfo?.createTime) }}</div>
          </div>
        </div>

        <div v-if="showReviewTabs" class="tab-filters audit-detail-tabs">
          <button class="tab-btn" :class="{ active: reviewDetailTab === 'result' }" @click="reviewDetailTab = 'result'">
            审核结果
          </button>
          <button class="tab-btn" :class="{ active: reviewDetailTab === 'opinion' }" @click="reviewDetailTab = 'opinion'">
            审核意见
          </button>
        </div>

        <div v-if="!showReviewTabs || reviewDetailTab === 'result'" class="audit-result-card" :class="[reviewStageCardClass, { 'with-opinion': showAuditOpinionCard && !showReviewTabs }]">
          <div class="audit-result-head">
            <div class="audit-result-icon">{{ reviewStageIcon }}</div>
            <div class="audit-result-main">
              <div class="audit-result-title" :class="reviewStageCardClass">{{ reviewStageTitle }}</div>
              <div class="audit-result-sub">{{ reviewStageSubText }}</div>
            </div>
          </div>
          <div v-if="showAuditOpinionCard && !showReviewTabs" class="audit-opinion-content">
            <div class="audit-opinion-title">❗ 未通过原因</div>
            {{ auditOpinionText }}
          </div>
        </div>

        <div v-else class="audit-opinion-panel">
          <div v-for="item in reviewOpinionRows" :key="item.label" class="audit-opinion-row">
            <div class="audit-opinion-row-label">{{ item.label }}</div>
            <div class="audit-opinion-row-value">{{ item.value || '—' }}</div>
          </div>
        </div>

        <div class="flow-footer">
          <button class="btn-default" @click="backToList">返回列表</button>
          <button v-if="detailInfo?.auditStatus === 'rejected'" class="btn-primary" @click="openStep(1)">修改后重新投递</button>
          <button v-else-if="detailInfo?.auditStatus === 'approved'" class="btn-primary" @click="openStep(4)">进入确认签约</button>
        </div>
      </div>
    </template>

    <template v-else-if="currentStep === 4">
      <div class="flow-card">
        <div class="flow-status-bar">
          <div class="flow-status-icon">✓</div>
          <div>
            <div class="flow-status-title">审核通过</div>
            <div class="flow-status-sub">{{ detailInfo?.signStatusText || '签约进行中' }}</div>
          </div>
        </div>

        <div v-if="showReviewTabs" class="tab-filters audit-detail-tabs">
          <button class="tab-btn" :class="{ active: reviewDetailTab === 'result' }" @click="reviewDetailTab = 'result'">
            审核结果
          </button>
          <button class="tab-btn" :class="{ active: reviewDetailTab === 'opinion' }" @click="reviewDetailTab = 'opinion'">
            审核意见
          </button>
        </div>

        <div v-if="!showReviewTabs || reviewDetailTab === 'result'" class="sign-info-card">
          <div class="sign-cover">📖</div>
          <div class="sign-info-main">
            <div class="sign-info-title">{{ form.scriptName || '未命名剧本' }}</div>
            <div class="sign-info-grid">
              <div class="sign-info-label">分类</div>
              <div class="sign-info-value">{{ themeLabel }}</div>
              <div class="sign-info-label">承诺集数</div>
              <div class="sign-info-value">{{ form.totalEpisodes || '—' }} 集</div>
              <div class="sign-info-label">男女频</div>
              <div class="sign-info-value">{{ genderLabel }}</div>
              <div class="sign-info-label">作品类型</div>
              <div class="sign-info-value">{{ workTypeLabel }}</div>
              <div class="sign-info-label">剧本总字数</div>
              <div class="sign-info-value">{{ scriptWordCountText }}</div>
              <div class="sign-info-label">授权方式</div>
              <div class="sign-info-value">{{ authModeLabel }}</div>
              <div class="sign-info-label">合同类型</div>
              <div class="sign-info-value">{{ authTypeLabel }}</div>
              <div class="sign-info-label">授权性质</div>
              <div class="sign-info-value">{{ authNatureLabel }}</div>
              <div class="sign-info-label">转授权权利</div>
              <div class="sign-info-value">{{ subLicenseRightLabel }}</div>
              <div class="sign-info-label">维权权利</div>
              <div class="sign-info-value">{{ rightsProtectionLabel }}</div>
              <div class="sign-info-label">审核状态</div>
              <div class="sign-info-value"><span class="overview-tag green">✅ {{ detailInfo?.auditStatusText || '审核通过' }}</span></div>
              <div class="sign-info-label">签约状态</div>
              <div class="sign-info-value"><span class="overview-tag orange">{{ detailInfo?.signStatusText || '待签约' }}</span></div>
            </div>
          </div>
        </div>
        <div v-else class="audit-opinion-panel">
          <div v-for="item in reviewOpinionRows" :key="item.label" class="audit-opinion-row">
            <div class="audit-opinion-row-label">{{ item.label }}</div>
            <div class="audit-opinion-row-value">{{ item.value || '—' }}</div>
          </div>
        </div>

        <div class="flow-footer">
          <button class="btn-default" @click="backToList">返回列表</button>
          <button class="btn-primary" @click="goToContractEntry">去签约</button>
        </div>
      </div>
    </template>

    <template v-else>
      <div>
        <div v-if="showReviewTabs" class="tab-filters audit-detail-tabs">
          <button class="tab-btn" :class="{ active: reviewDetailTab === 'result' }" @click="reviewDetailTab = 'result'">
            审核结果
          </button>
          <button class="tab-btn" :class="{ active: reviewDetailTab === 'opinion' }" @click="reviewDetailTab = 'opinion'">
            审核意见
          </button>
        </div>

        <div v-if="!showReviewTabs || reviewDetailTab === 'result'" class="success-card">
          <div class="success-icon success-icon-green">✓</div>
          <div class="success-title">签约完成！</div>
          <div class="success-desc">恭喜您完成剧本《{{ form.scriptName || '—' }}》的签约流程。</div>
          <div class="success-meta success-meta-green">
            <div>剧本名称：<strong>{{ form.scriptName || '—' }}</strong></div>
            <div>总集数：<strong>{{ form.totalEpisodes || '—' }} 集</strong></div>
            <div>签约状态：<strong>{{ detailInfo?.signStatusText || '已签约' }}</strong></div>
            <div>完成时间：<strong>{{ formatDateTime(detailInfo?.updateTime) }}</strong></div>
          </div>
          <div class="success-btns">
            <button class="btn-default" @click="backToList">返回剧本列表</button>
            <button class="btn-primary" @click="goToContractEntry">查看我的合同</button>
          </div>
        </div>
        <div v-else class="audit-opinion-panel">
          <div v-for="item in reviewOpinionRows" :key="item.label" class="audit-opinion-row">
            <div class="audit-opinion-row-label">{{ item.label }}</div>
            <div class="audit-opinion-row-value">{{ item.value || '—' }}</div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import dayjs from 'dayjs'
import { Message } from '@arco-design/web-vue'
import { useRoute, useRouter } from 'vue-router'
import { getScriptSubmission, listDramaCategoryTags, saveScriptSubmissionDraft, submitScriptSubmission } from '@/api/submission'
import { uploadFile } from '@/api/file'
import type { DramaCategoryTag, ScriptSubmissionDetail, ScriptSubmissionFileItem, ScriptSubmissionSaveParams } from '@/types'

type ViewMode = 'form' | 'success'

type EditableFile = ScriptSubmissionFileItem & {
  uid: string
}

const route = useRoute()
const router = useRouter()

const viewMode = ref<ViewMode>('form')
const savingDraft = ref(false)
const submitting = ref(false)
const detailInfo = ref<ScriptSubmissionDetail | null>(null)
const mainFile = ref<EditableFile | null>(null)
const fileHistory = ref<EditableFile[]>([])
const mainInputRef = ref<HTMLInputElement | null>(null)
const categoryOptions = ref<DramaCategoryTag[]>([])
const selectedThemeParentId = ref<number | undefined>(undefined)
const successSnapshot = reactive({
  scriptName: '',
  totalEpisodes: 0,
  submitTime: '',
})

const form = reactive({
  scriptId: undefined as number | undefined,
  videoProjectId: '',
  contractId: undefined as number | undefined,
  scriptName: '',
  submissionLength: 1 as number | undefined,
  workType: 1 as number | undefined,
  scriptType: 1 as number | undefined,
  authMode: 1 as number | undefined,
  authType: '',
  scriptWordCount: undefined as number | undefined,
  scriptIntro: '',
  authorName: '',
  authorPenName: '',
  authorIdNumber: '',
  totalEpisodes: undefined as number | undefined,
  genderTarget: 3 as number | undefined,
  themeType: undefined as number | undefined,
  authNature: 1 as number | undefined,
  subLicenseRight: 1 as number | undefined,
  rightsProtection: 1 as number | undefined,
  remark: '',
})

const submissionLengthOptions = [
  { label: '一卡', value: 1 },
  { label: '二卡', value: 2 },
  { label: '完本', value: 3 },
]

const workTypeOptions = [
  { label: '剧本', value: 1 },
  { label: '小说', value: 2 },
]

const scriptTypeOptions = [
  { label: '真人剧', value: 1 },
  { label: 'AI漫剧', value: 2 },
  { label: 'AI真人剧', value: 3 },
]

const authModeOptions = [
  { label: '作品授权', value: 1 },
  { label: '作品转让', value: 2 },
]

const authTypeOptions = [
  { label: '独家授权协议', value: 'exclusive' },
  { label: '非独家授权协议', value: 'non_exclusive' },
  { label: '买断版权协议', value: 'buyout' },
  { label: '联合开发协议', value: 'joint' },
]

const genderOptions = [
  { label: '男频', value: 1 },
  { label: '女频', value: 2 },
  { label: '男女通用', value: 3 },
]

const authNatureOptions = [
  { label: '独占授权', value: 1 },
  { label: '排他授权', value: 2 },
  { label: '普通授权', value: 3 },
]

const subLicenseRightOptions = [
  { label: '含转授权权利', value: 1 },
  { label: '不含转授权权利', value: 2 },
]

const rightsProtectionOptions = [
  { label: '含维权权利', value: 1 },
  { label: '不含维权权利', value: 2 },
]


const stepItems = [
  { step: 1, label: '填写基本信息' },
  { step: 2, label: '提交完成' },
  { step: 3, label: '审核' },
  { step: 4, label: '确认签约' },
  { step: 5, label: '签约完成' },
]

const editable = computed(() => !detailInfo.value || detailInfo.value.editable)
const reachedStep = computed(() => {
  if (viewMode.value === 'success') return 2
  return detailInfo.value?.currentStep || 1
})
const openedStep = ref<number | null>(null)
const reviewDetailTab = ref<'result' | 'opinion'>('result')
const currentStep = computed(() => openedStep.value || reachedStep.value)
const isRejectedReeditStep = computed(() => detailInfo.value?.auditStatus === 'rejected' && currentStep.value === 1)
const isHistoryStep = computed(() => currentStep.value < reachedStep.value && !isRejectedReeditStep.value)
const isReadonlyForm = computed(() => !editable.value || isHistoryStep.value)
const displayFiles = computed(() => fileHistory.value)
const currentMainVersion = computed(() => detailInfo.value?.latestMainVersion || mainFile.value?.versionNo || 1)
const currentAiFile = computed(() => mainFile.value || fileHistory.value.find((item) => item.isCurrent === 1) || null)
const isAiReviewFailed = computed(() => Number(currentAiFile.value?.aiReviewStatus) === 2)
const auditOpinionText = computed(() => detailInfo.value?.remark || currentAiFile.value?.aiReviewResult || currentAiFile.value?.aiReviewMessage || '')
const showAuditOpinionCard = computed(() => (detailInfo.value?.auditStatus === 'rejected' || isAiReviewFailed.value) && !!auditOpinionText.value)
const hasReviewOpinionTab = computed(() => Boolean(detailInfo.value?.auditOpinion?.trim() || detailInfo.value?.rejectDetails?.trim()))
const showReviewTabs = computed(() => [3, 4, 5].includes(currentStep.value) && hasReviewOpinionTab.value)
const reviewOpinionRows = computed(() => [
  { label: '审核意见', value: detailInfo.value?.auditOpinion?.trim() || '' },
  { label: '拒绝原因详情', value: detailInfo.value?.rejectDetails?.trim() || '' },
])
const reviewStageCardClass = computed(() => {
  if (detailInfo.value?.auditStatus === 'rejected' || isAiReviewFailed.value) return 'reject'
  if (detailInfo.value?.auditStatus === 'approved') return 'pass'
  return 'pending'
})
const reviewStageIcon = computed(() => {
  if (detailInfo.value?.auditStatus === 'rejected' || isAiReviewFailed.value) return '❌'
  if (detailInfo.value?.auditStatus === 'approved') return '✅'
  return '🔍'
})
const reviewStageTitle = computed(() => {
  if (detailInfo.value?.auditStatus === 'rejected') return '审核未通过'
  if (isAiReviewFailed.value) return '评审失败'
  if (detailInfo.value?.auditStatus === 'approved') return '审核通过'
  return '审核中'
})
const reviewStageSubText = computed(() => {
  if (detailInfo.value?.auditStatus === 'rejected') {
    return `审核时间：${formatDateTime(detailInfo.value?.updateTime)}`
  }
  if (isAiReviewFailed.value) {
    return currentAiFile.value?.aiReviewMessage || 'AI评审失败，请重新提交或稍后重试。'
  }
  if (detailInfo.value?.auditStatus === 'approved') {
    return `审核时间：${formatDateTime(detailInfo.value?.updateTime)} · 审核员：剧本评审组`
  }
  return '剧本正在审核中...'
})
const genderLabel = computed(() => optionLabel(genderOptions, form.genderTarget, '—'))
const themeChildOptions = computed(() => categoryOptions.value.find((item) => item.id === selectedThemeParentId.value)?.children || [])
const flatCategoryOptions = computed(() => categoryOptions.value.flatMap((item) => item.children || []))
const themeLabel = computed(() => flatCategoryOptions.value.find((item) => item.id === form.themeType)?.tagName || '—')
const workTypeLabel = computed(() => optionLabel(workTypeOptions, form.workType, '—'))
const scriptTypeLabel = computed(() => optionLabel(scriptTypeOptions, form.scriptType, '—'))
const authModeLabel = computed(() => optionLabel(authModeOptions, form.authMode, '—'))
const authTypeLabel = computed(() => optionLabel(authTypeOptions, form.authType, '—'))
const authNatureLabel = computed(() => optionLabel(authNatureOptions, form.authNature, '—'))
const subLicenseRightLabel = computed(() => optionLabel(subLicenseRightOptions, form.subLicenseRight, '—'))
const rightsProtectionLabel = computed(() => optionLabel(rightsProtectionOptions, form.rightsProtection, '—'))
const scriptWordCountText = computed(() => form.scriptWordCount ? `${Number(form.scriptWordCount).toLocaleString()} 字` : '—')
const successDisplay = computed(() => ({
  scriptName: successSnapshot.scriptName || detailInfo.value?.scriptName || form.scriptName || '—',
  totalEpisodes: successSnapshot.totalEpisodes
    ? `${successSnapshot.totalEpisodes} 集`
    : detailInfo.value?.totalEpisodes
      ? `${detailInfo.value.totalEpisodes} 集`
      : form.totalEpisodes
        ? `${form.totalEpisodes} 集`
        : '— 集',
  submitTime: successSnapshot.submitTime || formatDateTime(detailInfo.value?.createTime || detailInfo.value?.updateTime) || '—',
  statusText: detailInfo.value?.auditStatusText || '审核中',
}))

onMounted(() => {
  loadCategoryOptions()
  handleRouteChange()
})

watch(selectedThemeParentId, (parentId, oldParentId) => {
  if (oldParentId === undefined || parentId === oldParentId) return
  form.themeType = undefined
})

watch(categoryOptions, () => {
  syncThemeParent()
})

watch(() => form.themeType, () => {
  syncThemeParent()
})

watch(() => route.fullPath, () => {
  handleRouteChange()
})

watch(hasReviewOpinionTab, (visible) => {
  if (!visible && reviewDetailTab.value === 'opinion') {
    reviewDetailTab.value = 'result'
  }
})

async function handleRouteChange() {
  openedStep.value = null
  const scriptId = Number(route.query.scriptId || 0)
  const submitted = route.query.submitted === '1'

  if (!scriptId) {
    resetForm()
    viewMode.value = 'form'
    return
  }

  try {
    const detail = await getScriptSubmission(scriptId)
    applyDetail(detail)
    if (submitted) {
      successSnapshot.scriptName = detail.scriptName || ''
      successSnapshot.totalEpisodes = detail.totalEpisodes || 0
      successSnapshot.submitTime = detail.updateTime || detail.createTime || dayjs().format('YYYY-MM-DD HH:mm:ss')
      viewMode.value = 'success'
    } else {
      viewMode.value = 'form'
    }
  } catch (error) {
    console.error(error)
  }
}

function applyDetail(detail: ScriptSubmissionDetail) {
  detailInfo.value = detail
  form.scriptId = detail.scriptId
  form.videoProjectId = detail.videoProjectId || ''
  form.contractId = detail.contractId || undefined
  form.scriptName = detail.scriptName || ''
  form.submissionLength = detail.submissionLength || 1
  form.workType = detail.workType || 1
  form.scriptType = detail.scriptType || 1
  form.authMode = detail.authMode || 1
  form.authType = detail.authType || ''
  form.scriptWordCount = detail.scriptWordCount || undefined
  form.scriptIntro = detail.scriptIntro || ''
  form.authorName = detail.authorName || ''
  form.authorPenName = detail.authorPenName || ''
  form.authorIdNumber = detail.authorIdNumber || ''
  form.totalEpisodes = detail.totalEpisodes || undefined
  form.genderTarget = detail.genderTarget || 3
  form.themeType = detail.themeType || undefined
  syncThemeParent()
  form.authNature = detail.authNature || 1
  form.subLicenseRight = detail.subLicenseRight || 1
  form.rightsProtection = detail.rightsProtection || 1
  form.remark = detail.remark || ''

  const mainFiles = detail.files
    .filter((item) => item.fileType === 1)
    .map(toEditableFile)
  fileHistory.value = mainFiles
  mainFile.value = mainFiles.find((item) => item.isCurrent === 1) || mainFiles[0] || null
}

async function loadCategoryOptions() {
  try {
    categoryOptions.value = await listDramaCategoryTags()
    syncThemeParent()
  } catch (error) {
    console.error(error)
    Message.error('分类加载失败')
  }
}

function syncThemeParent() {
  if (!form.themeType || !categoryOptions.value.length) return
  const parent = categoryOptions.value.find((item) => item.children?.some((child) => child.id === form.themeType))
  if (parent) selectedThemeParentId.value = parent.id
}

function backToList() {
  router.push('/portal/submissions')
}

function goToContractEntry() {
  const contractId = detailInfo.value?.contractId || form.contractId
  if (contractId) {
    router.push(`/portal/contracts/${contractId}`)
    return
  }
  router.push('/portal/contracts')
}

function startCreate() {
  resetForm()
  router.replace('/portal/submissions/upload')
  viewMode.value = 'form'
}

function resetForm() {
  openedStep.value = null
  reviewDetailTab.value = 'result'
  detailInfo.value = null
  form.scriptId = undefined
  form.videoProjectId = ''
  form.contractId = undefined
  form.scriptName = ''
  form.submissionLength = 1
  form.workType = 1
  form.scriptType = 1
  form.authMode = 1
  form.authType = ''
  form.scriptWordCount = undefined
  form.scriptIntro = ''
  form.authorName = ''
  form.authorPenName = ''
  form.authorIdNumber = ''
  form.totalEpisodes = undefined
  form.genderTarget = 3
  selectedThemeParentId.value = undefined
  form.themeType = undefined
  form.authNature = 1
  form.subLicenseRight = 1
  form.rightsProtection = 1
  form.remark = ''
  mainFile.value = null
  fileHistory.value = []
  successSnapshot.scriptName = ''
  successSnapshot.totalEpisodes = 0
  successSnapshot.submitTime = ''
}

async function handleSaveDraft() {
  if (!validateForm()) return
  savingDraft.value = true
  try {
    const id = await saveScriptSubmissionDraft(buildPayload())
    form.scriptId = id
    if (!detailInfo.value) {
      detailInfo.value = createLocalDetail(id)
    }
    Message.success('草稿已保存')
    router.replace({
      path: '/portal/submissions/upload',
      query: { scriptId: String(id) },
    })
  } catch (error) {
    console.error(error)
  } finally {
    savingDraft.value = false
  }
}

async function handleSubmit() {
  if (!validateForm()) return
  submitting.value = true
  try {
    const id = await submitScriptSubmission(buildPayload())
    form.scriptId = id
    successSnapshot.scriptName = form.scriptName
    successSnapshot.totalEpisodes = form.totalEpisodes || 0
    successSnapshot.submitTime = dayjs().format('YYYY-MM-DD HH:mm:ss')
    viewMode.value = 'success'
    router.replace({
      path: '/portal/submissions/upload',
      query: { scriptId: String(id), submitted: '1' },
    })
  } catch (error) {
    console.error(error)
  } finally {
    submitting.value = false
  }
}

function validateForm() {
  if (!form.scriptName) return showError('请填写剧本名称')
  if (!form.submissionLength) return showError('请选择投稿篇幅')
  if (!form.workType) return showError('请选择作品类型')
  if (!form.scriptType) return showError('请选择剧本类型')
  if (!form.authMode) return showError('请选择授权方式')
  if (!form.authType) return showError('请选择合同类型')
  if (!form.scriptWordCount) return showError('请填写剧本总字数')
  if (!form.scriptIntro) return showError('请填写剧本简介')
  if (!form.authorName) return showError('请填写作者姓名')
  if (!form.authorPenName) return showError('请填写作者笔名')
  if (!form.authorIdNumber) return showError('请填写作者身份证号')
  if (!form.totalEpisodes) return showError('请填写总集数')
  if (!form.genderTarget) return showError('请选择男女频')
  if (!form.themeType) return showError('请选择题材类型')
  if (!form.authNature) return showError('请选择授权性质')
  if (!form.subLicenseRight) return showError('请选择转授权权利')
  if (!form.rightsProtection) return showError('请选择维权权利')
  if (!mainFile.value?.fileUrl) return showError('请上传主剧本文件')
  return true
}

function showError(message: string) {
  Message.error(message)
  return false
}

function buildPayload(): ScriptSubmissionSaveParams {
  return {
    scriptId: form.scriptId,
    videoProjectId: form.videoProjectId || undefined,
    contractId: form.contractId,
    scriptName: form.scriptName,
    submissionLength: form.submissionLength,
    workType: form.workType,
    scriptType: form.scriptType,
    authMode: form.authMode,
    authType: form.authType || undefined,
    scriptWordCount: form.scriptWordCount,
    scriptIntro: form.scriptIntro,
    authorName: form.authorName,
    authorPenName: form.authorPenName,
    authorIdNumber: form.authorIdNumber,
    totalEpisodes: form.totalEpisodes,
    genderTarget: form.genderTarget,
    themeType: form.themeType,
    authNature: form.authNature,
    subLicenseRight: form.subLicenseRight,
    rightsProtection: form.rightsProtection,
    remark: form.remark,
    files: mainFile.value
      ? [{
          fileId: mainFile.value.fileId,
          fileType: mainFile.value.fileType,
          attachmentType: mainFile.value.attachmentType,
          displayName: mainFile.value.displayName,
          fileName: mainFile.value.fileName,
          fileUrl: mainFile.value.fileUrl,
          fileExt: mainFile.value.fileExt,
          fileSize: mainFile.value.fileSize,
          pageCount: mainFile.value.pageCount,
          sortNo: 1,
          remark: mainFile.value.remark,
        }]
      : [],
  }
}

function triggerMainUpload() {
  if (isReadonlyForm.value) return
  const input = mainInputRef.value
  if (!input) return
  try {
    if (typeof input.showPicker === 'function') {
      input.showPicker()
      return
    }
  } catch (error) {
    console.warn('showPicker failed, fallback to click', error)
  }
  input.click()
}


async function onMainSelected(event: Event) {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return
  if (!validateUploadFile(file)) {
    target.value = ''
    return
  }
  try {
    const url = await uploadFile(file, 'script')
    const nextVersion = (detailInfo.value?.latestMainVersion || mainFile.value?.versionNo || 0) + 1
    const uploadedFile: EditableFile = {
      uid: createUid(),
      fileType: 1,
      attachmentType: 0,
      displayName: file.name,
      fileName: file.name,
      fileUrl: url,
      fileExt: suffixOf(file.name),
      fileSize: file.size,
      pageCount: undefined,
      versionNo: nextVersion,
      isCurrent: 1,
      uploadStatus: 1,
      uploadProgress: 100,
      sortNo: 1,
      remark: '',
    }
    fileHistory.value = fileHistory.value
      .map((item) => ({ ...item, isCurrent: 0 }))
      .filter((item) => item.fileUrl !== uploadedFile.fileUrl)
    fileHistory.value.unshift(uploadedFile)
    mainFile.value = uploadedFile
    if (detailInfo.value) {
      detailInfo.value.latestMainVersion = nextVersion
    }
    Message.success('剧本文件上传成功')
  } catch (error) {
    console.error(error)
  } finally {
    target.value = ''
  }
}

function validateUploadFile(file: File) {
  const suffix = suffixOf(file.name)
  const allowedSuffixes = ['.pdf', '.doc', '.docx', '.txt']
  if (!allowedSuffixes.includes(suffix)) {
    Message.error('仅支持 PDF / Word / TXT 文件')
    return false
  }
  if (file.size > 20 * 1024 * 1024) {
    Message.error('单文件不能超过 20MB')
    return false
  }
  return true
}

function previewFile(url?: string) {
  if (!url) return
  window.open(url, '_blank')
}

function toEditableFile(file: ScriptSubmissionFileItem): EditableFile {
  return {
    ...file,
    uid: createUid(),
  }
}

function createLocalDetail(scriptId: number): ScriptSubmissionDetail {
  return {
    scriptId,
    scriptCode: detailInfo.value?.scriptCode,
    videoProjectId: form.videoProjectId,
    contractId: form.contractId,
    scriptName: form.scriptName,
    submissionLength: form.submissionLength,
    workType: form.workType,
    scriptType: form.scriptType,
    authMode: form.authMode,
    authType: form.authType,
    scriptWordCount: form.scriptWordCount,
    scriptIntro: form.scriptIntro,
    authorName: form.authorName,
    authorPenName: form.authorPenName,
    authorIdNumber: form.authorIdNumber,
    totalEpisodes: form.totalEpisodes,
    genderTarget: form.genderTarget,
    themeType: form.themeType,
    authNature: form.authNature,
    subLicenseRight: form.subLicenseRight,
    rightsProtection: form.rightsProtection,
    submitStatus: 0,
    auditStatus: 'draft',
    auditStatusText: '草稿',
    signStatus: 'unsigned',
    signStatusText: '未签约',
    currentStep: 1,
    editable: true,
    remark: form.remark,
    latestMainVersion: detailInfo.value?.latestMainVersion || 1,
    createTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
    updateTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
    files: mainFile.value ? [mainFile.value] : [],
  }
}


function stepSubText(step: number) {
  if (currentStep.value === step) return '当前步骤'
  if (currentStep.value > step) return '已完成'
  if (step === 3) return '1–3工作日'
  if (step === 4) return '平台发起'
  if (step === 5) return '签约完成'
  return '待完成'
}

function formatDateTime(value?: string) {
  return value ? dayjs(value).format('YYYY-MM-DD HH:mm:ss') : '—'
}

function formatFileSize(size?: number) {
  if (!size) return '—'
  if (size < 1024) return `${size} B`
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`
  return `${(size / 1024 / 1024).toFixed(1)} MB`
}

function suffixOf(name?: string) {
  if (!name || !name.includes('.')) return ''
  return name.slice(name.lastIndexOf('.')).toLowerCase()
}

function createUid() {
  return `${Date.now()}_${Math.random().toString(36).slice(2, 10)}`
}

function optionLabel<T extends string | number>(options: { label: string; value: T }[], value?: T, fallback = '—') {
  return options.find((item) => item.value === value)?.label || fallback
}

function canOpenStep(step: number) {
  return step <= reachedStep.value
}

function openStep(step: number) {
  if (!canOpenStep(step)) return
  openedStep.value = step
}

function backToCurrentStep() {
  openedStep.value = null
}
</script>

<style scoped>
.submissions-page {
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', sans-serif;
  font-size: 14px;
  color: #1d2129;
}

.page-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16px;
  gap: 16px;
}

.page-title {
  font-size: 20px;
  font-weight: 800;
  margin: 0 0 3px;
  color: #1d2129;
}

.page-sub {
  font-size: 13px;
  color: #86909c;
  margin: 0;
}

.tab-filters {
  display: flex;
  gap: 3px;
  background: #f2f3f5;
  padding: 3px;
  border-radius: 6px;
  flex-shrink: 0;
  flex-wrap: wrap;
}

.tab-btn {
  padding: 5px 14px;
  font-size: 12px;
  border: none;
  border-radius: 4px;
  background: transparent;
  color: #86909c;
  cursor: pointer;
  font-family: inherit;
  white-space: nowrap;
  transition: all .15s;
}

.tab-btn strong {
  margin-left: 4px;
  font-weight: 600;
}

.tab-btn.active {
  background: #165dff;
  color: #fff;
  font-weight: 600;
}

.audit-detail-tabs {
  margin-bottom: 16px;
}

.audit-opinion-panel {
  background: #fff;
  border: 1px solid #e5e6eb;
  border-radius: 12px;
  padding: 8px 20px;
}

.audit-opinion-row {
  display: flex;
  gap: 24px;
  padding: 16px 0;
  border-bottom: 1px solid #f2f3f5;
}

.audit-opinion-row:last-child {
  border-bottom: none;
}

.audit-opinion-row-label {
  flex: 0 0 96px;
  color: #86909c;
  font-size: 13px;
  line-height: 22px;
}

.audit-opinion-row-value {
  flex: 1;
  color: #1d2129;
  font-size: 14px;
  line-height: 22px;
  white-space: pre-wrap;
  word-break: break-word;
}

.toolbar-card {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.search-box {
  flex: 0 0 340px;
  display: flex;
  align-items: center;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  background: #fff;
  overflow: hidden;
}

.search-input {
  flex: 1;
  border: none;
  outline: none;
  padding: 7px 12px;
  font-size: 13px;
  font-family: inherit;
}

.search-btn {
  padding: 0 12px;
  border: none;
  background: transparent;
  color: #999;
  font-size: 13px;
  cursor: pointer;
  font-family: inherit;
}

.search-btn:hover {
  color: #165dff;
}

.toolbar-actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
  align-items: center;
}

.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  height: 32px;
  padding: 0 15px;
  border-radius: 6px;
  border: 1px solid transparent;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all .15s;
  white-space: nowrap;
  font-family: inherit;
}

.btn:disabled,
.pager-btn:disabled {
  opacity: .55;
  cursor: not-allowed;
}

.btn-primary {
  background: #165dff;
  color: #fff;
  border-color: #165dff;
}

.btn-primary:hover:not(:disabled) {
  background: #4080ff;
  border-color: #4080ff;
}

.btn-default {
  background: #fff;
  color: #4e5969;
  border-color: #e5e6eb;
}

.btn-default:hover:not(:disabled) {
  color: #165dff;
  border-color: #165dff;
}

.table-card,
.form-card,
.success-card,
.steps-card {
  background: #fff;
  border: 1px solid #e5e6eb;
  border-radius: 8px;
  overflow: hidden;
}

.submission-table,
.file-table {
  width: 100%;
  border-collapse: collapse;
}

.submission-table th,
.file-table th {
  padding: 10px 12px;
  text-align: left;
  font-size: 12px;
  font-weight: 600;
  color: #86909c;
  background: #f7f8fa;
  border-bottom: 1px solid #e5e6eb;
  white-space: nowrap;
}

.submission-table td,
.file-table td {
  padding: 12px;
  border-bottom: 1px solid #f2f3f5;
  font-size: 13px;
  color: #4e5969;
  vertical-align: middle;
}

.submission-table tr:last-child td,
.file-table tr:last-child td {
  border-bottom: none;
}

.script-cell,
.file-name-wrap {
  display: flex;
  gap: 10px;
  align-items: center;
}

.script-cover {
  width: 44px;
  height: 60px;
  border-radius: 4px;
  background: linear-gradient(145deg,#0d1b2a,#1a4080,#4d88e0);
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255,255,255,.85);
  font-size: 18px;
  flex-shrink: 0;
}

.file-icon {
  width: 36px;
  height: 36px;
  border-radius: 4px;
  background: #e8f3ff;
  color: #165dff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
}

.script-name,
.file-name {
  font-size: 13px;
  font-weight: 600;
  color: #1d2129;
  margin-bottom: 3px;
}

.script-meta,
.file-meta {
  font-size: 11px;
  color: #86909c;
}

.status-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 2px 8px;
  border-radius: 3px;
  border: 1px solid;
  font-size: 11px;
  font-weight: 500;
  white-space: nowrap;
}

.status-pill.success,
.status-pill.signed {
  background: #e8ffea;
  color: #00b42a;
  border-color: #b7eb8f;
}

.status-pill.warning,
.status-pill.pending {
  background: #fff7e8;
  color: #ff7d00;
  border-color: #ffd591;
}

.status-pill.danger {
  background: #ffece8;
  color: #f53f3f;
  border-color: #ffb0ad;
}

.status-pill.draft,
.status-pill.plain {
  background: #f2f3f5;
  color: #86909c;
  border-color: #e5e6eb;
}

.link-btn {
  border: none;
  background: none;
  padding: 0;
  font-size: 12px;
  color: #165dff;
  cursor: pointer;
  font-family: inherit;
}

.link-btn:hover {
  text-decoration: underline;
}

.link-btn.danger {
  color: #f53f3f;
}

.action-wrap,
.footer-actions,
.pager-actions {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}

.loading-wrap,
.empty-wrap {
  padding: 48px 0;
  text-align: center;
  color: #86909c;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.empty-cell,
.empty-file-cell {
  padding: 48px 12px !important;
  text-align: center;
  color: #86909c;
}

.empty-icon {
  font-size: 36px;
}

.empty-title {
  font-size: 15px;
  font-weight: 600;
  color: #1d2129;
}

.empty-wrap p {
  margin: 0;
  font-size: 13px;
}

.spinner {
  width: 20px;
  height: 20px;
  border: 2px solid #e5e6eb;
  border-top-color: #165dff;
  border-radius: 50%;
  animation: spin .7s linear infinite;
}

@keyframes spin { to { transform: rotate(360deg); } }

.pager {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  border-top: 1px solid #e5e6eb;
  background: #fff;
  font-size: 13px;
  color: #999;
}

.pager-btn {
  min-width: 30px;
  height: 30px;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  background: #fff;
  color: #555;
  font-size: 13px;
  cursor: pointer;
  font-family: inherit;
  transition: all .12s;
}

.pager-btn:hover:not(:disabled) {
  border-color: #165dff;
  color: #165dff;
}

.crumb-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
}

.crumb-link {
  border: none;
  background: transparent;
  color: #165dff;
  font-size: 13px;
  cursor: pointer;
  padding: 0;
  font-family: inherit;
}

.crumb-split {
  color: #c9cdd4;
}

.crumb-title {
  font-size: 15px;
  font-weight: 700;
  color: #1d2129;
}

.steps-card {
  padding: 18px 24px;
  display: flex;
  align-items: center;
  overflow-x: auto;
  margin-bottom: 14px;
}

.step-item {
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

.step-dot {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #e8e8e8;
  color: #999;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
}

.step-dot.active,
.step-dot.done {
  background: #165dff;
  color: #fff;
}

.step-text {
  margin-left: 7px;
  color: #999;
  font-size: 13px;
  white-space: nowrap;
}

.step-text.active {
  color: #165dff;
  font-weight: 600;
}

.step-line {
  flex: 1;
  width: 60px;
  min-width: 24px;
  max-width: 60px;
  height: 1px;
  background: #e0e0e0;
  margin: 0 10px;
}

.step-line.done {
  background: #165dff;
}

.form-card {
  padding: 24px 32px 32px;
  overflow: visible;
}

.readonly-banner {
  margin-bottom: 18px;
  padding: 10px 12px;
  border-radius: 6px;
  background: #fff7e8;
  color: #ff7d00;
  border: 1px solid #ffd591;
  font-size: 13px;
}

.section-block + .section-block {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
}

.section-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.section-title {
  font-size: 15px;
  font-weight: 700;
  color: #1a1a2e;
}

.section-desc {
  font-size: 12px;
  color: #86909c;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px 24px;
}

.field-row {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.field-row.full {
  grid-column: 1 / -1;
}

.field-label {
  font-size: 13px;
  font-weight: 500;
  color: #333;
}

.field-label.required::before {
  content: '*';
  color: #f53f3f;
  margin-right: 4px;
}

.field-main,
.textarea-wrap,
.inline-field {
  position: relative;
}

.field-input,
.field-select,
.field-textarea,
.mini-select {
  width: 100%;
  box-sizing: border-box;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  background: #f7f8fa;
  padding: 9px 12px;
  font-size: 13px;
  color: #333;
  outline: none;
  font-family: inherit;
}

.field-input:focus,
.field-select:focus,
.field-textarea:focus,
.mini-select:focus {
  border-color: #165dff;
  background: #fff;
}

.field-input:disabled,
.field-select:disabled,
.field-textarea:disabled,
.mini-select:disabled {
  background: #f7f8fa;
  color: #86909c;
}

.field-textarea {
  min-height: 108px;
  resize: vertical;
  line-height: 1.7;
}

.field-count {
  position: absolute;
  right: 12px;
  bottom: 8px;
  font-size: 12px;
  color: #c9cdd4;
}

.inline-field .field-input {
  padding-right: 48px;
}

.field-unit {
  position: absolute;
  right: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: #86909c;
  font-size: 13px;
}

.radio-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  min-height: 36px;
  align-items: center;
}

.radio-item {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #333;
  cursor: pointer;
  white-space: nowrap;
}

.radio-item input {
  accent-color: #165dff;
}

.radio-item.active {
  color: #165dff;
  font-weight: 500;
}

.radio-item.disabled {
  cursor: not-allowed;
  color: #86909c;
}

.upload-panel {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 240px;
  gap: 14px;
  margin-bottom: 16px;
}

.upload-main,
.upload-side {
  border: 1px dashed #d0d9ff;
  border-radius: 8px;
  background: #f5f8ff;
  padding: 24px;
}

.upload-main {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.upload-icon {
  font-size: 32px;
  margin-bottom: 10px;
}

.upload-title {
  font-size: 14px;
  font-weight: 700;
  color: #1a1a2e;
}

.upload-desc,
.upload-side-tip {
  margin: 6px 0 16px;
  font-size: 12px;
  color: #86909c;
  line-height: 1.7;
}

.upload-side {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.hidden-input {
  display: none;
}

.file-table-wrap {
  border: 1px solid #e5e6eb;
  border-radius: 8px;
  overflow: hidden;
  background: #fff;
}

.mini-select {
  width: auto;
  height: 28px;
  padding: 0 8px;
  background: #fff;
}

.mono {
  font-family: monospace;
}

.summary-block {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.summary-item {
  padding: 14px;
  border-radius: 8px;
  background: #f7f8fa;
  display: flex;
  flex-direction: column;
  gap: 5px;
  color: #86909c;
  font-size: 12px;
}

.summary-item strong {
  color: #1d2129;
  font-size: 13px;
}

.footer-actions {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
  justify-content: flex-end;
}

.footer-actions.center {
  justify-content: center;
}

.flow-card {
  max-width: 860px;
  margin: 0 auto;
  padding: 28px 32px 32px;
  background: #fff;
  border: 1px solid #e5e6eb;
  border-radius: 8px;
}

.flow-card-hd {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.flow-card-title {
  font-size: 17px;
  font-weight: 700;
  color: #1a1a2e;
}

.flow-card-desc {
  margin-top: 4px;
  font-size: 13px;
  color: #86909c;
}

.script-overview-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 18px 20px;
  margin-bottom: 20px;
  border: 1px solid #e5e6eb;
  border-radius: 10px;
  background: #fff;
}

.script-overview-icon,
.sign-cover {
  width: 50px;
  height: 68px;
  border-radius: 6px;
  background: linear-gradient(145deg, #0d1b2a, #1a4080, #4d88e0);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}

.sign-cover {
  width: 80px;
  height: 110px;
  border-radius: 8px;
  font-size: 32px;
}

.script-overview-main,
.sign-info-main {
  flex: 1;
  min-width: 0;
}

.script-overview-title,
.sign-info-title {
  font-size: 15px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 4px;
}

.sign-info-title {
  font-size: 16px;
  margin-bottom: 16px;
}

.script-overview-meta {
  font-size: 12px;
  color: #86909c;
  margin-bottom: 8px;
}

.script-overview-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.overview-tag {
  display: inline-flex;
  align-items: center;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  border: 1px solid #e5e6eb;
}

.overview-tag.purple {
  color: #722ed1;
  background: #f9f0ff;
  border-color: #d3adf7;
}

.overview-tag.blue {
  color: #165dff;
  background: #e6f4ff;
  border-color: #91caff;
}

.overview-tag.green {
  color: #00b42a;
  background: #f6ffed;
  border-color: #b7eb8f;
}

.overview-tag.orange {
  color: #ff7d00;
  background: #fff7e8;
  border-color: #ffd591;
}

.script-overview-side {
  text-align: right;
  flex-shrink: 0;
}

.script-overview-side-label {
  font-size: 12px;
  color: #86909c;
  margin-bottom: 4px;
}

.script-overview-side-value {
  font-size: 13px;
  color: #4e5969;
  font-weight: 500;
}

.audit-result-card {
  margin-bottom: 20px;
  padding: 16px 20px;
  border-radius: 10px;
  border: 1px solid #e5e6eb;
  background: #fff;
}

.audit-result-card.pass {
  background: #f6ffed;
  border-color: #b7eb8f;
}

.audit-result-card.pending {
  background: #e6f4ff;
  border-color: #91caff;
}

.audit-result-card.reject {
  padding: 20px 24px;
  background: #fff2f0;
  border-color: #ffccc7;
}

.audit-result-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.audit-result-card.with-opinion .audit-result-head {
  margin-bottom: 16px;
}

.audit-result-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
  background: #fff;
  border: 2px solid #e5e6eb;
}

.audit-result-card.pass .audit-result-icon {
  background: #f0fff7;
  border-color: #52c41a;
}

.audit-result-card.pending .audit-result-icon {
  border-color: #91caff;
}

.audit-result-card.reject .audit-result-icon {
  width: 44px;
  height: 44px;
  background: #fff1f0;
  border-color: #ff4d4f;
  font-size: 22px;
}

.audit-result-main {
  min-width: 0;
}

.audit-result-title {
  font-size: 15px;
  font-weight: 700;
}

.audit-result-title.pass {
  color: #135200;
}

.audit-result-title.pending {
  color: #165dff;
}

.audit-result-title.reject {
  color: #a8071a;
}

.audit-result-sub {
  margin-top: 2px;
  font-size: 12px;
  color: #86909c;
}

.audit-result-card.pass .audit-result-sub {
  color: #52c41a;
}

.audit-result-card.pending .audit-result-sub {
  color: #165dff;
}

.audit-result-card.reject .audit-result-sub {
  color: #ff4d4f;
}

.audit-opinion-content {
  padding: 14px 16px;
  border-radius: 8px;
  border: 1px solid #ffa39e;
  background: #fff;
  font-size: 13px;
  line-height: 1.9;
  color: #4e5969;
  white-space: pre-wrap;
}

.audit-opinion-title {
  margin-bottom: 6px;
  font-size: 13px;
  font-weight: 600;
  color: #a8071a;
}

.flow-status-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 18px;
  margin-bottom: 24px;
  border-radius: 8px;
  border: 1px solid #b7eb8f;
  background: #f6ffed;
}

.flow-status-icon {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  background: #52c41a;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  flex-shrink: 0;
}

.flow-status-title {
  font-size: 14px;
  font-weight: 700;
  color: #135200;
}

.flow-status-sub {
  margin-top: 2px;
  font-size: 12px;
  color: #52c41a;
}

.sign-info-card {
  display: flex;
  gap: 20px;
  align-items: flex-start;
  padding: 24px;
  margin-bottom: 16px;
  border: 1px solid #e5e6eb;
  border-radius: 10px;
  background: #fff;
}

.sign-info-grid {
  display: grid;
  grid-template-columns: 100px 1fr;
  gap: 10px 0;
  font-size: 13px;
}

.sign-info-label {
  color: #86909c;
}

.sign-info-value {
  color: #1d2129;
  text-align: right;
}

.flow-footer {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.success-card {
  max-width: 600px;
  margin: 0 auto;
  padding: 60px 32px;
  text-align: center;
}

.success-icon {
  width: 72px;
  height: 72px;
  margin: 0 auto 20px;
  border-radius: 50%;
  background: #f0fff7;
  border: 2px solid #00b96b;
  color: #00b96b;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
}

.success-icon-green {
  background: linear-gradient(135deg, #00b42a, #52c41a);
  border-color: transparent;
  color: #fff;
}

.success-title {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 10px;
}

.success-desc {
  font-size: 13px;
  line-height: 1.8;
  color: #666;
  margin-bottom: 28px;
}

.success-meta {
  margin: 0 auto 24px;
  border-radius: 8px;
  background: #f7f8fa;
  padding: 16px 20px;
  text-align: left;
  line-height: 2;
  color: #666;
  font-size: 13px;
}

.success-meta strong {
  color: #1a1a2e;
}

.success-meta-green {
  background: #f0fff7;
  border: 1px solid #b7eb8f;
}

@media (max-width: 1200px) {
  .page-top,
  .toolbar-card {
    flex-direction: column;
    align-items: stretch;
  }

  .toolbar-actions {
    margin-left: 0;
  }

  .upload-panel,
  .form-grid,
  .summary-block,
  .sign-info-card {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .submission-table,
  .file-table {
    min-width: 760px;
  }

  .table-card,
  .file-table-wrap {
    overflow-x: auto;
  }

  .form-card,
  .steps-card,
  .success-card,
  .flow-card {
    padding: 18px;
  }

  .search-box {
    flex-basis: auto;
  }
}


/* 投递剧本表单：贴近上传短剧页面 */
.form-steps-card {
  padding: 14px 18px 18px;
}
.steps-bar {
  display: flex;
  align-items: flex-start;
  position: relative;
  width: 100%;
}
.form-steps-card .step-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  text-align: center;
}
.form-steps-card .step-item.clickable {
  cursor: pointer;
}
.form-steps-card .step-item.clickable:hover .step-label,
.form-steps-card .step-item.clickable:hover .step-sub {
  color: #165dff;
}
.form-steps-card .step-dot {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  border: 2px solid #e5e6eb;
  background: #fff;
  color: #86909c;
  margin-bottom: 6px;
  position: relative;
  z-index: 1;
}
.form-steps-card .step-dot.now {
  border-color: #165dff;
  background: #165dff;
  color: #fff;
}
.form-steps-card .step-dot.done {
  border-color: #00b42a;
  background: #00b42a;
  color: #fff;
}
.form-steps-card .step-label {
  font-size: 12px;
  font-weight: 600;
  color: #86909c;
}
.form-steps-card .step-label.now {
  color: #165dff;
}
.form-steps-card .step-sub {
  font-size: 11px;
  color: #c9cdd4;
  margin-top: 2px;
}
.form-steps-card .step-line {
  position: absolute;
  top: 13px;
  left: 50%;
  right: -50%;
  width: auto;
  min-width: 0;
  max-width: none;
  height: 2px;
  background: #e5e6eb;
  z-index: 0;
  margin: 0;
}
.form-steps-card .step-line.done {
  background: #00b42a;
}
.submission-upload-card {
  padding: 0;
  overflow: hidden;
}
.card-hd {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 18px;
  border-bottom: 1px solid #f0f0f0;
}
.hd-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: #e8f3ff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}
.hd-title {
  font-size: 14px;
  font-weight: 600;
}
.hd-desc {
  font-size: 12px;
  color: #86909c;
  margin-top: 2px;
}
.readonly-tip {
  margin: 16px 18px 0;
  padding: 10px 14px;
  background: #fffbe6;
  border-left: 3px solid #faad14;
  border-radius: 4px;
  font-size: 12px;
  color: #ad6800;
}
.readonly-panel {
  opacity: .88;
}
.submission-upload-card .form-body {
  padding: 24px 32px 32px;
}
.submission-upload-card .req {
  color: #f53f3f;
}
.s-hd {
  font-size: 15px;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 16px;
}
.fr {
  display: flex;
  align-items: center;
  margin-bottom: 16px;
}
.fr-lbl {
  width: 110px;
  flex-shrink: 0;
  text-align: right;
  padding-right: 16px;
  font-size: 13px;
  color: #333;
  line-height: 1.5;
}
.fr-val {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.inp-box,
.sel-box {
  display: flex;
  align-items: center;
  background: #f7f8fa;
  border: 1px solid #e8e8e8;
  border-radius: 6px;
  overflow: hidden;
  transition: border-color .15s;
}
.category-select {
  max-width: 420px;
}
.inp-box:focus-within,
.sel-box:focus-within {
  border-color: #165dff;
  background: #fff;
}
.fr-input,
.fr-select {
  flex: 1;
  border: none;
  outline: none;
  padding: 9px 12px;
  font-size: 13px;
  background: transparent;
  color: #333;
  font-family: inherit;
}
.fr-select {
  appearance: none;
  cursor: pointer;
}
.id-input {
  letter-spacing: 1px;
}
.inp-cnt {
  font-size: 12px;
  color: #bbb;
  padding: 0 12px;
  white-space: nowrap;
  flex-shrink: 0;
}
.inp-unit {
  font-size: 13px;
  color: #666;
  padding: 8px 14px;
  border-left: 1px solid #e8e8e8;
  background: #f0f0f0;
  white-space: nowrap;
  flex-shrink: 0;
}
.sel-caret {
  font-size: 14px;
  color: #999;
  padding: 0 12px;
  pointer-events: none;
  flex-shrink: 0;
}
.ta-box {
  background: #f7f8fa;
  border: 1px solid #e8e8e8;
  border-radius: 6px;
  padding: 10px 12px;
  transition: border-color .15s;
}
.ta-box:focus-within {
  border-color: #165dff;
  background: #fff;
}
.fr-textarea {
  width: 100%;
  border: none;
  outline: none;
  background: transparent;
  font-size: 13px;
  color: #333;
  resize: none;
  font-family: inherit;
  line-height: 1.7;
  box-sizing: border-box;
}
.ta-cnt {
  text-align: right;
  font-size: 12px;
  color: #bbb;
  margin-top: 4px;
}
.fr-radio-group {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
}
.fr-radio {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 13px;
  color: #333;
  user-select: none;
}
.fr-radio input[type="radio"] {
  display: none;
}
.fr-radio::before {
  content: '';
  width: 16px;
  height: 16px;
  border-radius: 50%;
  border: 2px solid #d9d9d9;
  flex-shrink: 0;
  display: inline-block;
  transition: all .15s;
}
.fr-radio.active::before {
  border-color: #165dff;
  background: #165dff;
  box-shadow: inset 0 0 0 3px #fff;
}
.file-section-hd {
  margin-top: 28px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
  margin-bottom: 6px;
}
.file-section-desc {
  font-size: 13px;
  color: #999;
  margin-bottom: 16px;
}
.drop-zone {
  display: block;
  border: 2px dashed #c8d8ff;
  border-radius: 8px;
  background: #f5f8ff;
  padding: 32px;
  text-align: center;
  margin-bottom: 16px;
  cursor: pointer;
  transition: all .2s;
  outline: none;
}
.drop-zone:hover {
  border-color: #165dff;
  background: #eef3ff;
}
.drop-zone:focus-visible {
  border-color: #165dff;
  box-shadow: 0 0 0 3px rgba(22, 93, 255, .12);
}
.drop-zone.disabled {
  cursor: default;
}
.drop-icon {
  font-size: 36px;
  margin-bottom: 10px;
}
.drop-text {
  font-size: 14px;
  color: #333;
  margin-bottom: 4px;
}
.drop-sub {
  font-size: 12px;
  color: #999;
  margin-bottom: 3px;
}
.link {
  color: #165dff;
  text-decoration: underline;
  cursor: pointer;
}
.ep-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}
.ep-bar-title {
  font-size: 13px;
  font-weight: 600;
  color: #1d2129;
}
.no-episodes {
  padding: 16px;
  text-align: center;
  color: #86909c;
  border: 1px solid #f0f0f0;
  border-radius: 6px;
  background: #fafafa;
  font-size: 13px;
}
.ep-head,
.ep-row {
  display: grid;
  grid-template-columns: 2fr 100px 100px 120px 100px 90px;
  align-items: center;
}
.ep-head {
  padding: 8px 12px;
  background: #fafafa;
  border: 1px solid #f0f0f0;
  border-radius: 6px 6px 0 0;
  font-size: 12px;
  color: #86909c;
}
.ep-row {
  padding: 10px 12px;
  border: 1px solid #f0f0f0;
  border-top: none;
  background: #fff;
}
.ep-row:last-child {
  border-radius: 0 0 6px 6px;
}
.ep-name {
  font-size: 12px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.ep-size {
  font-size: 12px;
  color: #666;
}
.ep-status {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 3px;
}
.ep-status.success {
  border: 1px solid #b7eb8f;
  color: #00b42a;
  background: #e8ffea;
}
.link-red {
  border: none;
  background: transparent;
  padding: 0;
  font-size: 12px;
  color: #f53f3f;
  cursor: pointer;
  font-family: inherit;
}
.link-red:hover {
  text-decoration: underline;
}
.submission-upload-card .form-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  border-top: 1px solid #f0f0f0;
  margin: 0;
}
.footer-right {
  display: flex;
  gap: 10px;
}
.btn-default {
  padding: 8px 20px;
  border: 1px solid #e5e6eb;
  border-radius: 6px;
  background: #fff;
  font-size: 13px;
  color: #1d2129;
  cursor: pointer;
  font-family: inherit;
  transition: all .15s;
}
.btn-default:hover:not(:disabled) {
  border-color: #165dff;
  color: #165dff;
}
.btn-outline {
  padding: 8px 20px;
  border: 1px solid #165dff;
  border-radius: 6px;
  background: #fff;
  font-size: 13px;
  color: #165dff;
  cursor: pointer;
  font-family: inherit;
  transition: all .15s;
}
.btn-outline:hover:not(:disabled) {
  background: #e8f3ff;
}
.btn-primary {
  padding: 8px 22px;
  border: none;
  border-radius: 6px;
  background: #165dff;
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  font-family: inherit;
  transition: all .15s;
}
.btn-primary:hover:not(:disabled) {
  background: #4080ff;
}
.btn-primary:disabled {
  opacity: .6;
  cursor: not-allowed;
}
.success-btns {
  display: flex;
  gap: 12px;
  justify-content: center;
}
.script-summary-block {
  margin-top: 20px;
}
@media (max-width: 900px) {
  .fr {
    align-items: flex-start;
    flex-direction: column;
  }
  .fr-lbl {
    width: auto;
    text-align: left;
    padding-right: 0;
  }
  .ep-head,
  .ep-row {
    grid-template-columns: 220px 90px 90px 130px 100px 90px;
    min-width: 720px;
  }
  .script-file-list {
    overflow-x: auto;
  }
  .script-overview-card,
  .sign-info-card,
  .flow-footer {
    flex-direction: column;
  }
  .script-overview-side,
  .sign-info-value {
    text-align: left;
  }
  .sign-info-grid {
    grid-template-columns: 1fr;
  }
}

</style>
