<template>
  <div class="upload-page">

    <!-- 步骤条 -->
    <div class="steps-card">
      <div class="steps-bar">
        <div
          v-for="(s, i) in steps"
          :key="s.label"
          class="step-item"
          :class="{ clickable: canOpenStep(i + 1) }"
          @click="openStep(i + 1)"
        >
          <div class="step-dot"
            :class="{ now: i === step - 1, done: i < step - 1, dim: i > step - 1 && i >= 3 }">
            <span v-if="i < step - 1">✓</span>
            <span v-else>{{ i + 1 }}</span>
          </div>
          <div class="step-label" :class="{ now: i === step - 1, dim: i > step - 1 && i >= 3 }">{{ s.label }}</div>
          <div class="step-sub" :class="{ dim: i > step - 1 && i >= 3 }">{{ s.sub }}</div>
          <div v-if="i < steps.length - 1" class="step-line" :class="{ done: i < step - 1 }"></div>
        </div>
      </div>
    </div>

    <!-- 步骤1：填写基本信息 -->
    <div v-if="step === 1" class="form-card">
      <div class="card-hd">
        <div class="hd-icon">📄</div>
        <div>
          <div class="hd-title">填写基本信息</div>
          <div class="hd-desc">请如实填写短剧信息，平台将根据填写内容进行审核</div>
        </div>
      </div>

      <div v-if="isReadonlyStep" class="readonly-tip">当前为已完成流程查看模式，仅可查看，不能编辑</div>
      <div class="form-body" :class="{ 'readonly-panel': isReadonlyStep }">

        <!-- ① 剧壳信息 -->
        <div class="s-hd">剧壳信息</div>

        <!-- 作品名称 -->
        <div class="fr">
          <div class="fr-lbl"><span class="req">*</span> 作品名称</div>
          <div class="fr-val">
            <div class="inp-box">
              <input v-model="form.title" class="fr-input" placeholder="请输入（审核通过后不支持修改作品名称）" maxlength="20" />
              <span class="inp-cnt">{{ form.title.length }}/20</span>
            </div>
          </div>
        </div>

        <!-- 站外付费别名 -->
        <div class="fr">
          <div class="fr-lbl">站外付费别名</div>
          <div class="fr-val">
            <div class="inp-box">
              <input v-model="form.paidAlias" class="fr-input" placeholder="请输入" maxlength="20" />
              <span class="inp-cnt">{{ (form.paidAlias || '').length }}/20</span>
            </div>
          </div>
        </div>

        <!-- 站外免费别名 -->
        <div class="fr">
          <div class="fr-lbl">站外免费别名</div>
          <div class="fr-val">
            <div class="inp-box">
              <input v-model="form.freeAlias" class="fr-input" placeholder="请输入" maxlength="20" />
              <span class="inp-cnt">{{ (form.freeAlias || '').length }}/20</span>
            </div>
          </div>
        </div>

        <!-- 作品简介 -->
        <div class="fr" style="align-items:flex-start">
          <div class="fr-lbl" style="padding-top:10px"><span class="req">*</span> 作品简介</div>
          <div class="fr-val">
            <div class="ta-box">
              <textarea v-model="form.synopsis" class="fr-textarea" placeholder="请简要介绍剧情内容（10-200字）" rows="5" maxlength="200"></textarea>
              <div class="ta-cnt">{{ form.synopsis.length }}/200</div>
            </div>
          </div>
        </div>

        <!-- 承诺总集数 -->
        <div class="fr">
          <div class="fr-lbl"><span class="req">*</span> 承诺总集数</div>
          <div class="fr-val">
            <div class="inp-box" style="max-width:420px">
              <input v-model.number="form.totalEpisodes" class="fr-input" type="number" min="1" max="9999" placeholder="请输入（提交后不可修改）" />
              <span class="inp-unit">集</span>
            </div>
          </div>
        </div>

        <!-- 总时长 -->
        <div class="fr">
          <div class="fr-lbl"><span class="req">*</span> 总时长</div>
          <div class="fr-val">
            <div class="inp-box" style="max-width:420px">
              <input v-model.number="form.totalDuration" class="fr-input" type="number" min="1" placeholder="请输入总时长" />
              <span class="inp-unit">分钟</span>
            </div>
          </div>
        </div>

        <!-- 是否首发 -->
        <div class="fr">
          <div class="fr-lbl"><span class="req">*</span> 是否首发</div>
          <div class="fr-val">
            <a-select v-model="form.isFirstRelease" class="form-select" :style="{ maxWidth: '420px' }" placeholder="请选择">
              <a-option :value="1">首发</a-option>
              <a-option :value="2">非首发</a-option>
            </a-select>
          </div>
        </div>

        <!-- 首发时间（仅首发时显示） -->
        <div v-if="form.isFirstRelease === 1" class="fr" style="align-items:flex-start">
          <div class="fr-lbl" style="padding-top:10px"><span class="req">*</span> 首发时间</div>
          <div class="fr-val">
            <a-select v-model="form.firstReleaseTimeType" class="form-select" :style="{ maxWidth: '420px' }" placeholder="请选择">
              <a-option :value="1">由乙方自定</a-option>
              <a-option :value="2">选择时间</a-option>
            </a-select>
            <div v-if="form.firstReleaseTimeType === 2" style="display:flex;align-items:center;gap:8px;margin-top:8px">
              <input v-model="firstReleaseDatePart" type="date" class="fr-date" style="width:160px" @change="syncFirstReleaseTime" />
              <a-select v-model="firstReleaseHourPart" class="form-select" :style="{ width: '90px' }" placeholder="时" @change="syncFirstReleaseTime">
                <a-option v-for="h in 24" :key="h - 1" :value="String(h - 1).padStart(2, '0')">{{ String(h - 1).padStart(2, '0') }} 时</a-option>
              </a-select>
            </div>
          </div>
        </div>

        <!-- 转免时间 -->
        <div class="fr" style="align-items:flex-start">
          <div class="fr-lbl" style="padding-top:10px"><span class="req">*</span> 转免时间</div>
          <div class="fr-val">
            <a-select v-model="form.freeTimeType" class="form-select" :style="{ maxWidth: '420px' }" placeholder="请选择">
              <a-option :value="1">由乙方自定</a-option>
              <a-option :value="2">选择时间</a-option>
            </a-select>
            <div v-if="form.freeTimeType === 2" style="display:flex;align-items:center;gap:8px;margin-top:8px">
              <input v-model="freeDatePart" type="date" class="fr-date" style="width:160px" @change="syncFreeTime" />
              <a-select v-model="freeHourPart" class="form-select" :style="{ width: '90px' }" placeholder="时" @change="syncFreeTime">
                <a-option v-for="h in 24" :key="h - 1" :value="String(h - 1).padStart(2, '0')">{{ String(h - 1).padStart(2, '0') }} 时</a-option>
              </a-select>
            </div>
          </div>
        </div>

        <!-- 短剧类型 -->
        <div class="fr" style="align-items:flex-start">
          <div class="fr-lbl" style="padding-top:10px"><span class="req">*</span> 短剧类型</div>
          <div class="fr-val">
            <a-select v-model="form.dramaType" class="form-select" :style="{ maxWidth: '420px' }" placeholder="请选择短剧类型">
              <a-option :value="1">短剧</a-option>
              <a-option :value="2">AI真人剧</a-option>
              <a-option :value="3">漫剧</a-option>
              <a-option :value="4">解说漫剧</a-option>
            </a-select>
            <div class="fr-hint">请如实选择作品类型，提交后将不可修改。</div>
          </div>
        </div>

        <!-- 分类 -->
        <div class="fr" style="align-items:flex-start">
          <div class="fr-lbl" style="padding-top:10px"><span class="req">*</span> 作品分类</div>
          <div class="fr-val">
            <a-select v-model="selectedCategoryParentId" class="form-select category-select" placeholder="请选择一级分类">
              <a-option v-for="item in categoryOptions" :key="item.id" :value="item.id">{{ item.tagName }}</a-option>
            </a-select>
            <a-select v-model="form.category" class="form-select category-select" :disabled="!selectedCategoryParentId" placeholder="请选择二级分类">
              <a-option v-for="item in categoryChildOptions" :key="item.id" :value="String(item.id)">{{ item.tagName }}</a-option>
            </a-select>
            <div class="fr-hint">提交后将不可修改，平台会根据内容进行调整。</div>
          </div>
        </div>

        <!-- 男女频 -->
        <div class="fr">
          <div class="fr-lbl"><span class="req">*</span> 男女频</div>
          <div class="fr-val">
            <div class="fr-radio-group">
              <label class="fr-radio" :class="{ active: form.genderType === 'male' }">
                <input type="radio" v-model="form.genderType" value="male" />
                <span>男频</span>
              </label>
              <label class="fr-radio" :class="{ active: form.genderType === 'female' }">
                <input type="radio" v-model="form.genderType" value="female" />
                <span>女频</span>
              </label>
              <label class="fr-radio" :class="{ active: form.genderType === 'universal' }">
                <input type="radio" v-model="form.genderType" value="universal" />
                <span>通用</span>
              </label>
            </div>
          </div>
        </div>

        <!-- 是否AI作品 -->
        <div class="fr">
          <div class="fr-lbl"><span class="req">*</span> 是否AI作品</div>
          <div class="fr-val">
            <div class="fr-radio-group">
              <label class="fr-radio" :class="{ active: form.aiIdentifier === '1' }">
                <input type="radio" v-model="form.aiIdentifier" value="1" />
                <span>是</span>
              </label>
              <label class="fr-radio" :class="{ active: form.aiIdentifier === '0' }">
                <input type="radio" v-model="form.aiIdentifier" value="0" />
                <span>否</span>
              </label>
            </div>
          </div>
        </div>

        <!-- 横版封面图 -->
        <div class="fr" style="align-items:flex-start">
          <div class="fr-lbl" style="padding-top:8px"><span class="req">*</span> 横版封面图</div>
          <div class="fr-val" style="flex-direction:row;align-items:flex-start;gap:16px">
            <div class="cover-thumb cover-thumb-h"
              :class="{ 'has-img': form.coverUrl }"
              :style="form.coverUrl ? { backgroundImage: `url(${form.coverUrl})` } : {}"
              @click="triggerUpload('coverUrl')"
            >
              <template v-if="!form.coverUrl">
                <div class="ct-icon">🖼️</div>
                <div class="ct-txt">点击上传</div>
              </template>
              <div v-if="uploading.coverUrl" class="ct-loading">上传中…</div>
            </div>
            <div class="cover-req">
              封面图要求：<br>
              1. 比例：7:10<br>
              2. 分辨率：最小 350×500 像素<br>
              3. 大小：不超过 5MB<br>
              4. 格式：JPG、PNG
            </div>
          </div>
        </div>

        <!-- 竖版封面图 -->
        <div class="fr" style="align-items:flex-start">
          <div class="fr-lbl" style="padding-top:8px"><span class="req">*</span> 竖版封面图</div>
          <div class="fr-val" style="flex-direction:row;align-items:flex-start;gap:16px">
            <div class="cover-thumb cover-thumb-v"
              :class="{ 'has-img': form.coverUrlH }"
              :style="form.coverUrlH ? { backgroundImage: `url(${form.coverUrlH})` } : {}"
              @click="triggerUpload('coverUrlH')"
            >
              <template v-if="!form.coverUrlH">
                <div class="ct-icon">🖼️</div>
                <div class="ct-txt">点击上传</div>
              </template>
              <div v-if="uploading.coverUrlH" class="ct-loading">上传中…</div>
            </div>
            <div class="cover-req">
              封面图要求：<br>
              1. 比例：2:3<br>
              2. 分辨率：最小 480×720 像素<br>
              3. 大小：不超过 5MB<br>
              4. 格式：JPG、PNG
            </div>
          </div>
        </div>

        <!-- ② 合同信息 -->
        <div class="s-hd" style="margin-top:28px;padding-top:24px;border-top:1px solid #f0f0f0">合同信息</div>

        <!-- 合同类型 -->
        <div class="fr" style="align-items:flex-start">
          <div class="fr-lbl" style="padding-top:10px"><span class="req">*</span> 合同类型</div>
          <div class="fr-val">
            <a-select v-model="form.authType" class="form-select" :style="{ maxWidth: '420px' }" placeholder="请选择合同类型">
              <a-option value="exclusive">独家授权协议</a-option>
              <a-option value="non_exclusive">非独家授权协议</a-option>
              <a-option value="buyout">买断版权协议</a-option>
              <a-option value="joint">联合开发协议</a-option>
            </a-select>
            <div class="fr-hint">请选择与本短剧匹配的合同类型，提交后将不可修改，如需变更请联系平台客服。</div>
          </div>
        </div>

        <!-- 授权性质 -->
        <div class="fr">
          <div class="fr-lbl"><span class="req">*</span> 授权性质</div>
          <div class="fr-val">
            <a-select v-model="form.authNature" class="form-select" :style="{ maxWidth: '420px' }" placeholder="请选择">
              <a-option :value="1">独占授权</a-option>
              <a-option :value="2">排他授权</a-option>
              <a-option :value="3">普通授权</a-option>
            </a-select>
          </div>
        </div>

        <!-- 转授权权利 -->
        <div class="fr">
          <div class="fr-lbl"><span class="req">*</span> 转授权权利</div>
          <div class="fr-val">
            <a-select v-model="form.subLicenseRight" class="form-select" :style="{ maxWidth: '420px' }" placeholder="请选择">
              <a-option :value="1">含转授权权利</a-option>
              <a-option :value="2">不含转授权权利</a-option>
            </a-select>
          </div>
        </div>

        <!-- 维权权利 -->
        <div class="fr">
          <div class="fr-lbl"><span class="req">*</span> 维权权利</div>
          <div class="fr-val">
            <a-select v-model="form.rightsProtection" class="form-select" :style="{ maxWidth: '420px' }" placeholder="请选择">
              <a-option :value="1">含维权权利</a-option>
              <a-option :value="2">不含维权权利</a-option>
            </a-select>
          </div>
        </div>

        <!-- 运营模式 -->
        <div class="fr">
          <div class="fr-lbl"><span class="req">*</span> 运营模式</div>
          <div class="fr-val">
            <a-select v-model="form.operationMode" class="form-select" :style="{ maxWidth: '420px' }" placeholder="请选择">
              <a-option :value="1">付费模式</a-option>
              <a-option :value="2">免费模式</a-option>
              <a-option :value="3">付费+免费模式</a-option>
            </a-select>
          </div>
        </div>

        <!-- 隐藏 file input -->
        <input ref="fileInputRef" type="file" accept="image/*" style="display:none" @change="onFileChange" />
      </div>

      <div class="form-footer">
        <template v-if="isReadonlyStep">
          <button class="btn-default" @click="$router.push('/portal/dramas')">返回列表</button>
          <div class="footer-right">
            <button class="btn-primary" @click="backToCurrentStep">返回当前流程</button>
          </div>
        </template>
        <template v-else>
          <button class="btn-default" @click="$router.back()">取消</button>
          <div class="footer-right">
            <button class="btn-outline" :disabled="savingDraft" @click="saveDraft">
              {{ savingDraft ? '保存中…' : '保存草稿' }}
            </button>
            <button class="btn-primary" @click="goStep2">下一步：上传视频 →</button>
          </div>
        </template>
      </div>
    </div>

    <!-- 步骤2：上传视频 -->
    <div v-if="step === 2" class="form-card">
      <div class="card-hd">
        <div class="hd-icon">🎬</div>
        <div>
          <div class="hd-title">上传视频</div>
          <div class="hd-desc">
            短剧：<strong>《{{ form.title }}》</strong> · 承诺总集数：<span class="blue">{{ form.totalEpisodes }} 集</span>
          </div>
        </div>
      </div>

      <div v-if="isReadonlyStep" class="readonly-tip">当前为已完成流程查看模式，仅可查看，不能编辑</div>
      <div class="form-body" :class="{ 'readonly-panel': isReadonlyStep }">
        <!-- 上传方式选择 -->
        <div class="upload-type-group">
          <label class="upload-type-item disabled">
            <div class="type-radio">
            </div>
            <div>
              <div class="type-name-row">
                <span class="type-name type-name-dim">剧集上传</span>
                <span class="type-tag-disabled">暂未开放</span>
              </div>
              <div class="type-sub">直接上传视频文件</div>
            </div>
          </label>
          <label class="upload-type-item" :class="{ active: uploadMethod === 'baidu' }" @click="uploadMethod = 'baidu'">
            <div class="type-radio" :class="{ active: uploadMethod === 'baidu' }">
              <div v-if="uploadMethod === 'baidu'" class="type-radio-dot"></div>
            </div>
            <div>
              <div class="type-name">百度网盘</div>
              <div class="type-sub">填写网盘分享链接</div>
            </div>
          </label>
        </div>

        <!-- 直接上传区 -->
        <div v-if="uploadMethod === 'direct'">
          <div class="drop-zone"
            @dragover.prevent
            @drop.prevent="onDrop"
          >
            <div class="drop-icon">🎬</div>
            <div class="drop-text">将视频文件拖拽至此，或 <span class="link" @click="triggerVideoUpload">点击选择文件</span></div>
            <div class="drop-sub">支持 MP4 / MOV / AVI · 单集 ≤ 2GB · 可同时选择多集</div>
            <div class="drop-tip">建议按集数命名文件，如：EP01.mp4、EP02.mp4</div>
          </div>
          <input ref="videoInputRef" type="file" accept="video/*" multiple style="display:none" @change="onVideoChange" />

          <!-- 剧集列表 -->
          <div v-if="episodes.length" class="episode-list">
            <div class="ep-bar">
              <span class="ep-bar-title">剧集列表</span>
              <span class="ep-bar-count">已选 {{ episodes.length }} 集</span>
            </div>
            <div class="ep-head">
              <div>集数</div><div>文件名</div><div>大小</div><div>状态</div><div>操作</div>
            </div>
            <div v-for="(ep, i) in episodes" :key="i" class="ep-row">
              <div class="ep-num">EP{{ String(i + 1).padStart(2, '0') }}</div>
              <div class="ep-name">{{ ep.name }}</div>
              <div class="ep-size">{{ fmtSize(ep.size) }}</div>
              <div><span class="ep-status pending">待上传</span></div>
              <div><span class="link-red" @click="removeEp(i)">移除</span></div>
            </div>
          </div>
          <div v-else class="no-episodes">
            <span style="font-size:12px;color:#bbb">尚未选择任何视频文件</span>
          </div>
        </div>

        <!-- 百度网盘 -->
        <div v-if="uploadMethod === 'baidu'" class="baidu-box">
          <div class="baidu-hd">
            <span style="font-size:18px">☁️</span>
            <div>
              <div class="baidu-title">百度网盘链接</div>
              <div class="baidu-sub">请确保分享链接有效且包含完整集数，平台将通过链接获取视频文件</div>
            </div>
          </div>
          <div class="fi" style="margin-bottom:14px">
            <label>分享链接 <span class="req">*</span></label>
            <textarea v-model="form.netdiskLink" class="fi-textarea" placeholder="请粘贴百度网盘分享链接，例如：https://pan.baidu.com/s/xxxxxxxx" rows="3"></textarea>
          </div>
          <div class="fi" style="margin-bottom:14px">
            <label>提取码</label>
            <input v-model="form.netdiskCode" class="fi-input" placeholder="如有提取码请填写" />
          </div>
          <div class="fi">
            <label>补充说明 <span class="opt">（选填）</span></label>
            <textarea v-model="form.netdiskNotes" class="fi-textarea" placeholder="可填写集数说明、文件命名规则、特殊说明等" rows="3"></textarea>
          </div>
          <div class="baidu-warn">
            ⚠️ 请确保分享链接在审核期间（约3个工作日）保持有效，过期将影响审核进度
          </div>
        </div>
      </div>

      <div class="form-footer">
        <template v-if="isReadonlyStep">
          <button class="btn-default" @click="$router.push('/portal/dramas')">返回列表</button>
          <div class="footer-right">
            <button class="btn-primary" @click="backToCurrentStep">返回当前流程</button>
          </div>
        </template>
        <template v-else>
          <button class="btn-default" @click="step = 1">← 上一步</button>
          <div class="footer-right">
            <button class="btn-outline" :disabled="savingDraft" @click="saveDraft">
              {{ savingDraft ? '保存中…' : '保存草稿' }}
            </button>
            <button class="btn-primary" :disabled="submitting" @click="handleSubmit">
              {{ submitting ? '提交中…' : '提交审核 →' }}
            </button>
          </div>
        </template>
      </div>
    </div>

    <!-- 步骤3：提交完成 -->
    <div v-if="step === 3" class="success-card success-card-centered">
      <div class="success-icon">✅</div>
      <div class="success-title">短剧提交成功！</div>
      <div class="success-desc">
        您的短剧已成功提交审核。<br>审核结果将通过站内信通知您，请注意查收。
      </div>
      <div class="success-info">
        <div class="si-row"><span class="si-lbl">短剧名称</span><strong>《{{ form.title }}》</strong></div>
        <div class="si-row"><span class="si-lbl">承诺集数</span><strong>{{ form.totalEpisodes }} 集</strong></div>
        <div class="si-row"><span class="si-lbl">作品分类</span><strong>{{ form.category }}</strong></div>
        <div class="si-row"><span class="si-lbl">当前状态</span><span :class="step3StatusClass">{{ step3StatusText }}</span></div>
      </div>
      <div class="success-btns">
        <button class="btn-default" @click="$router.push('/portal/dramas')">返回短剧列表</button>
        <button class="btn-primary" @click="resetAndUploadAnother">继续上传短剧</button>
      </div>
    </div>

    <!-- 步骤4：审核状态（pending / reviewing / rejected） -->
    <div v-if="step === 4" class="form-card">
      <div class="card-hd">
        <div class="hd-icon">{{ step4Icon }}</div>
        <div>
          <div class="hd-title">{{ step4Title }}</div>
          <div class="hd-desc">{{ step4Desc }}</div>
        </div>
      </div>
      <div v-if="isReadonlyStep" class="readonly-tip">当前为已完成流程查看模式，仅可查看，不能编辑</div>
      <div class="form-body" :class="{ 'readonly-panel': isReadonlyStep }">
        <div class="detail-wrap">
          <div class="detail-cover">
            <div v-if="form.coverUrlH" class="detail-cover-img"
              :style="{ backgroundImage: `url(${form.coverUrlH})` }"></div>
            <div v-else class="detail-cover-placeholder">🎬</div>
          </div>
          <div class="detail-info">
            <div class="di-title">《{{ form.title || '—' }}》</div>
            <div class="di-row"><span class="di-lbl">分类</span><span>{{ form.category || '—' }}</span></div>
            <div class="di-row"><span class="di-lbl">承诺集数</span><span>{{ form.totalEpisodes ? form.totalEpisodes + ' 集' : '—' }}</span></div>
            <div class="di-row"><span class="di-lbl">男女频</span><span>{{ form.genderType === 'male' ? '男频' : form.genderType === 'female' ? '女频' : ['universal', 'general'].includes(form.genderType) ? '通用' : '—' }}</span></div>
            <div class="di-row"><span class="di-lbl">上传方式</span><span>{{ uploadMethod === 'baidu' ? '百度网盘' : '直接上传' }}</span></div>
            <div class="di-row">
              <span class="di-lbl">审核状态</span>
              <span class="di-badge" :class="step4BadgeClass">{{ step4BadgeText }}</span>
            </div>
          </div>
        </div>
        <div v-if="currentDrama?.auditStatus === 'rejected'" class="reject-box">
          <div class="reject-title">审核未通过</div>
          <div class="reject-desc">{{ currentDrama.auditOpinion || '审核未通过，请根据平台要求修改后重新上传。' }}</div>
        </div>
        <div v-else class="audit-tip">
          {{ step4Tip }}
        </div>
      </div>
      <div class="form-footer">
        <button class="btn-default" @click="$router.push('/portal/dramas')">返回列表</button>
        <div class="footer-right">
          <button v-if="currentDrama?.auditStatus === 'rejected'" class="btn-primary"
            @click="$router.push('/portal/dramas/upload')">重新上传短剧</button>
        </div>
      </div>
    </div>

    <!-- 步骤5：审核通过，待签约 -->
    <div v-if="step === 5" class="form-card">
      <div class="card-hd">
        <div class="hd-icon">✅</div>
        <div>
          <div class="hd-title">{{ step5Title }}</div>
          <div class="hd-desc">{{ step5Desc }}</div>
        </div>
      </div>
      <div class="form-body">
        <div class="detail-wrap">
          <div class="detail-cover">
            <div v-if="form.coverUrlH" class="detail-cover-img"
              :style="{ backgroundImage: `url(${form.coverUrlH})` }"></div>
            <div v-else class="detail-cover-placeholder">🎬</div>
          </div>
          <div class="detail-info">
            <div class="di-title">《{{ form.title || '—' }}》</div>
            <div class="di-row"><span class="di-lbl">分类</span><span>{{ form.category || '—' }}</span></div>
            <div class="di-row"><span class="di-lbl">承诺集数</span><span>{{ form.totalEpisodes ? form.totalEpisodes + ' 集' : '—' }}</span></div>
            <div class="di-row"><span class="di-lbl">男女频</span><span>{{ form.genderType === 'male' ? '男频' : form.genderType === 'female' ? '女频' : ['universal', 'general'].includes(form.genderType) ? '通用' : '—' }}</span></div>
            <div class="di-row">
              <span class="di-lbl">审核状态</span>
              <span class="di-badge badge-green">✅ 审核通过</span>
            </div>
            <div class="di-row">
              <span class="di-lbl">签约状态</span>
              <span class="di-badge" :class="step5SignBadgeClass">
                {{ step5SignBadgeText }}
              </span>
            </div>
          </div>
        </div>
        <div v-if="currentDrama?.signStatus === 'unsigned'" class="sign-prompt">
          <span style="font-size:18px">🎉</span>
          <div>
            <div style="font-weight:600;margin-bottom:4px">恭喜通过审核！</div>
            <div style="font-size:12px;color:#86909c">请等待平台端发起签约，开始与平台的收益合作。</div>
          </div>
        </div>
        <div v-else-if="currentDrama?.signStatus === 'pending'" class="audit-tip">
          签约申请已提交，平台将尽快与您确认合作细节，请耐心等待。
        </div>
        <div v-else-if="currentDrama?.signStatus === 'signed'" class="sign-prompt">
          <span style="font-size:18px">🤝</span>
          <div>
            <div style="font-weight:600;margin-bottom:4px">已完成签约</div>
            <div style="font-size:12px;color:#86909c">平台已完成签约，您可进入下一步补充发行资料。</div>
          </div>
        </div>
      </div>
      <div class="form-footer">
        <button class="btn-default" @click="$router.push('/portal/dramas')">返回列表</button>
      </div>
    </div>

    <!-- 步骤6：补充信息 -->
    <div v-if="step === 6" class="form-card">
      <div class="card-hd">
        <div class="hd-icon">📋</div>
        <div>
          <div class="hd-title">补充信息</div>
          <div class="hd-desc">签约成功！请补充作品发行所需的补充资料</div>
        </div>
      </div>
      <div class="form-body">

        <!-- 签约成功提示 -->
        <div class="s6-success-tip">
          <span style="font-size:20px">🤝</span>
          <div>
            <div style="font-size:13px;font-weight:600;color:#135200;">签约已确认，合同编号：{{ currentDrama?.contractNo || '—' }}</div>
          </div>
        </div>

        <!-- ① 制作信息 -->
        <div class="s6-section">
          <div class="s6-sec-hd">🏗️ 制作信息</div>
          <div class="s6-sec-body">
            <div class="s6-grid">
              <div class="s6-full">
                <div class="s6-lbl">制作金额范围 <span class="req">*</span></div>
                <a-select v-model="supp.productionBudget" class="form-select" :style="{ maxWidth: '320px' }" placeholder="请选择制作金额范围">
                  <a-option value="lt100">小于 100 万</a-option>
                  <a-option value="100to300">100 - 300 万</a-option>
                  <a-option value="gt300">300 万以上</a-option>
                </a-select>
              </div>
              <div>
                <div class="s6-lbl">制作机构</div>
                <input v-model="supp.productionCompany" class="s6-input" placeholder="请输入制作机构名称" />
              </div>
              <div>
                <div class="s6-lbl">制片人</div>
                <input v-model="supp.producer" class="s6-input" placeholder="请输入制片人姓名" />
              </div>
              <div>
                <div class="s6-lbl">导演</div>
                <input v-model="supp.director" class="s6-input" placeholder="请输入导演姓名" />
              </div>
              <div>
                <div class="s6-lbl">编辑</div>
                <input v-model="supp.editor" class="s6-input" placeholder="请输入编辑姓名" />
              </div>
            </div>
          </div>
        </div>

        <!-- ② 主要演员 -->
        <div class="s6-section">
          <div class="s6-sec-hd">🎭 主要演员</div>
          <div class="s6-sec-body">
            <div v-for="(actor, idx) in actors" :key="idx" class="s6-actor-row">
              <div>
                <div class="s6-lbl">演员姓名 <span class="req">*</span></div>
                <input v-model="actor.name" class="s6-input" placeholder="请输入演员姓名" />
              </div>
              <div style="flex:0 0 90px">
                <div class="s6-lbl">性别</div>
                <a-select v-model="actor.gender" class="form-select">
                  <a-option value="male">男</a-option>
                  <a-option value="female">女</a-option>
                  <a-option value="other">其他</a-option>
                </a-select>
              </div>
              <div style="flex:1.5">
                <div class="s6-lbl">演员介绍</div>
                <input v-model="actor.bio" class="s6-input" placeholder="简介（代表作、粉丝量等）" />
              </div>
              <button class="s6-del-btn" @click="removeActor(idx)">×</button>
            </div>
            <button class="s6-add-btn" @click="addActor">+ 添加演员</button>
          </div>
        </div>

        <!-- ③ 平台权益 -->
        <div class="s6-section">
          <div class="s6-sec-hd">📱 平台权益</div>
          <div class="s6-sec-body">
            <div class="s6-lbl" style="margin-bottom:10px">选择授权发行的媒体平台（可多选）</div>
            <div class="s6-platforms">
              <label v-for="p in platformOptions" :key="p.value"
                class="s6-plat-label"
                :class="{ active: platforms.includes(p.value) }">
                <input type="checkbox" :value="p.value" v-model="platforms" style="accent-color:#165dff" />
                {{ p.label }}
              </label>
            </div>
          </div>
        </div>

        <!-- ④ 内容信息 -->
        <div class="s6-section">
          <div class="s6-sec-hd">📝 内容信息</div>
          <div class="s6-sec-body" style="display:flex;flex-direction:column;gap:14px">
            <div>
              <div class="s6-lbl">卡点意见</div>
              <textarea v-model="supp.plotNotes" class="s6-textarea" placeholder="请填写剧情卡点及节奏建议" rows="3"></textarea>
            </div>
            <div>
              <div class="s6-lbl">短剧简介 <span class="req">*</span></div>
              <textarea v-model="supp.synopsis" class="s6-textarea" placeholder="请填写短剧简介，200字以内，用于平台展示" rows="4" maxlength="200"></textarea>
              <div style="text-align:right;font-size:11px;color:#c9cdd4;margin-top:3px">{{ (supp.synopsis||'').length }}/200</div>
            </div>
          </div>
        </div>

        <!-- ⑤ 提审材料 -->
        <div class="s6-section">
          <div class="s6-sec-hd">📎 提审材料</div>
          <div class="s6-sec-body" style="display:flex;flex-direction:column;gap:14px">
            <div v-for="mat in materials" :key="mat.key">
              <div class="s6-lbl">{{ mat.label }} <span v-if="mat.required" class="req">*</span></div>
              <label class="s6-upload-area" @dragover.prevent @drop.prevent="handleDrop($event, mat.key)">
                <input type="file" style="display:none" :accept="mat.accept" @change="handleFileChange($event, mat.key)" />
                <template v-if="uploadedFiles[mat.key]?.fileUrl">
                  <div style="font-size:16px">✅</div>
                  <div style="font-size:13px;color:#00b42a">{{ uploadedFiles[mat.key]?.fileName || fileNameFromUrl(uploadedFiles[mat.key]?.fileUrl) }}</div>
                  <div style="font-size:11px;color:#86909c;margin-top:2px">点击重新上传</div>
                </template>
                <template v-else-if="uploadingMaterials[mat.key]">
                  <div style="font-size:16px">⏳</div>
                  <div style="font-size:13px;color:#165dff">上传中…</div>
                  <div style="font-size:11px;color:#86909c;margin-top:2px">请稍候</div>
                </template>
                <template v-else>
                  <div style="font-size:22px;margin-bottom:6px">{{ mat.icon }}</div>
                  <div style="font-size:13px;color:#555">点击上传或拖拽文件至此</div>
                  <div style="font-size:11px;color:#86909c;margin-top:4px">{{ mat.hint }}</div>
                </template>
              </label>
            </div>
          </div>
        </div>

      </div>
      <div class="form-footer">
        <template v-if="isReadonlyStep">
          <button class="btn-default" @click="$router.push('/portal/dramas')">返回列表</button>
          <div class="footer-right">
            <button class="btn-primary" @click="backToCurrentStep">返回当前流程</button>
          </div>
        </template>
        <template v-else>
          <button class="btn-default" @click="$router.push('/portal/dramas')">稍后补充</button>
          <div class="footer-right">
            <button class="btn-primary" @click="submitSupplement">提交完成 ✓</button>
          </div>
        </template>
      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
import { computed, ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import { createDrama, saveDramaDraft, getDrama, submitDraft, getDramaSupplement, saveDramaSupplement, listDramaCategoryTags } from '@/api/drama'
import { uploadFile } from '@/api/file'
import type { DramaCategoryTag, DramaDetail, DramaSupplementMaterial } from '@/types'

const router = useRouter()
const route  = useRoute()

const step = ref(1)
const reachedStep = ref(1)
const submitting = ref(false)
const savingDraft = ref(false)
const uploadMethod = ref<'direct' | 'baidu'>('baidu')
const currentDramaId = ref<number | null>(null)
const currentDrama = ref<DramaDetail | null>(null)
const categoryOptions = ref<DramaCategoryTag[]>([])
const selectedCategoryParentId = ref<number | undefined>(undefined)

const form = reactive({
  title: '',
  synopsis: '',
  totalEpisodes: null as number | null,
  aiIdentifier: '0',
  category: '',
  dramaType: undefined as number | undefined,
  genderType: 'universal',
  paidAlias: '',
  freeAlias: '',
  coverUrl: '',
  coverUrlH: '',
  netdiskLink: '',
  netdiskCode: '',
  netdiskNotes: '',
  authType: '',
  totalDuration: null as number | null,
  isFirstRelease: null as number | null,
  firstReleaseTimeType: null as number | null,
  firstReleaseTime: '',
  freeTimeType: null as number | null,
  freeTime: '',
  authNature: null as number | null,
  subLicenseRight: null as number | null,
  rightsProtection: null as number | null,
  operationMode: null as number | null,
})

const uploading = reactive({ coverUrl: false, coverUrlH: false })

// 首发时间 / 转免时间 拆分辅助（格式：yyyy-MM-dd:HH）
const firstReleaseDatePart = ref('')
const firstReleaseHourPart = ref('')
const freeDatePart = ref('')
const freeHourPart = ref('')

function syncFirstReleaseTime() {
  if (firstReleaseDatePart.value && firstReleaseHourPart.value !== '') {
    form.firstReleaseTime = `${firstReleaseDatePart.value}:${firstReleaseHourPart.value}`
  }
}
function syncFreeTime() {
  if (freeDatePart.value && freeHourPart.value !== '') {
    form.freeTime = `${freeDatePart.value}:${freeHourPart.value}`
  }
}
/** 加载时将已存储的 yyyy-MM-dd:HH 字符串拆分回两个控件 */
function parseTimeFields() {
  if (form.firstReleaseTime) {
    const idx = form.firstReleaseTime.lastIndexOf(':')
    firstReleaseDatePart.value = form.firstReleaseTime.substring(0, idx)
    firstReleaseHourPart.value = form.firstReleaseTime.substring(idx + 1)
  }
  if (form.freeTime) {
    const idx = form.freeTime.lastIndexOf(':')
    freeDatePart.value = form.freeTime.substring(0, idx)
    freeHourPart.value = form.freeTime.substring(idx + 1)
  }
}

// ── 步骤6：补充信息 ──
const supp = reactive({
  productionBudget: '',
  productionCompany: '',
  producer: '',
  director: '',
  editor: '',
  plotNotes: '',
  synopsis: '',
})
const actors = ref([{ name: '', gender: 'male', bio: '' }])
const platforms = ref<string[]>([])
const uploadedFiles = reactive<Record<string, DramaSupplementMaterial | null>>({
  costTable: null,
  rightsDecl: null,
  productionProof: null,
  copyrightProof: null,
})
const uploadingMaterials = reactive<Record<string, boolean>>({
  costTable: false,
  rightsDecl: false,
  productionProof: false,
  copyrightProof: false,
})

const categoryChildOptions = computed(() => categoryOptions.value.find((item) => item.id === selectedCategoryParentId.value)?.children || [])

const platformOptions = [
  { value: 'douyin',   label: '抖音' },
  { value: 'wechat',   label: '微信' },
  { value: 'pinduoduo', label: '拼多多' },
  { value: 'hongguo',  label: '红果' },
]
const materials = [
  { key: 'costTable', materialType: 'cost_ratio', label: '成本比例配置表', required: true,  icon: '📊', accept: '.pdf,.xlsx,.xls,.jpg,.png', hint: '支持 PDF / Excel / 图片，≤ 20MB' },
  { key: 'rightsDecl', materialType: 'rights_declaration', label: '权利声明', required: true,  icon: '📜', accept: '.pdf,.doc,.docx,.jpg,.png', hint: '支持 PDF / Word / 图片，≤ 20MB' },
  { key: 'productionProof', materialType: 'production_proof', label: '剧目制作证明材料', required: true, icon: '🎞️', accept: '.pdf,.doc,.docx,.jpg,.png', hint: '支持 PDF / Word / 图片，≤ 20MB' },
  { key: 'copyrightProof', materialType: 'copyright_proof', label: '版权采买 & 播出授权证明材料', required: false, icon: '📄', accept: '.pdf,.doc,.docx,.jpg,.png', hint: '支持 PDF / Word / 图片，≤ 20MB' },
]

function addActor() {
  actors.value.push({ name: '', gender: 'male', bio: '' })
}
function removeActor(idx: number) {
  actors.value.splice(idx, 1)
}
async function handleFileChange(e: Event, key: string) {
  if (isReadonlyStep.value) return
  const file = (e.target as HTMLInputElement).files?.[0]
  if (file) await uploadMaterial(file, key)
  ;(e.target as HTMLInputElement).value = ''
}
async function handleDrop(e: DragEvent, key: string) {
  if (isReadonlyStep.value) return
  const file = e.dataTransfer?.files?.[0]
  if (file) await uploadMaterial(file, key)
}
async function submitSupplement() {
  if (!currentDramaId.value) return
  if (isReadonlyStep.value) return
  const missingRequired = materials.find((mat) => mat.required && !uploadedFiles[mat.key]?.fileUrl)
  if (missingRequired) {
    Message.warning(`请先上传${missingRequired.label}`)
    return
  }
  try {
    await saveDramaSupplement(currentDramaId.value, {
      ...supp,
      productionBudget: normalizeProductionBudgetValue(supp.productionBudget),
      actors: actors.value,
      platforms: platforms.value.join(','),
      materials: materials
        .map((mat) => uploadedFiles[mat.key])
        .filter((item): item is DramaSupplementMaterial => Boolean(item?.fileUrl)),
    })
    Message.success('补充信息已保存')
    router.push('/portal/dramas')
  } catch {
    Message.error('保存失败，请重试')
  }
}
const fileInputRef = ref<HTMLInputElement>()
const videoInputRef = ref<HTMLInputElement>()
const currentCoverField = ref<'coverUrl' | 'coverUrlH'>('coverUrl')
const episodes = ref<File[]>([])

const steps = [
  { label: '填写基本信息', sub: '当前步骤' },
  { label: '上传视频',     sub: '第二步' },
  { label: '提交完成',     sub: '已提交' },
  { label: '审核',         sub: '1–3工作日' },
  { label: '确认签约',     sub: '平台发起' },
  { label: '补充信息',     sub: '按需填写' },
]

const isReadonlyStep = computed(() => [1, 2, 6].includes(step.value) && reachedStep.value > step.value)
const dramaAuditStatus = computed(() => currentDrama.value?.auditStatus || '')
const dramaSignStatus = computed(() => currentDrama.value?.signStatus || '')

const step3StatusText = computed(() => {
  if (dramaAuditStatus.value === 'approved' && dramaSignStatus.value === 'signed') return '🤝 已签约'
  if (dramaAuditStatus.value === 'approved' && dramaSignStatus.value === 'pending') return '⏳ 签约进行中'
  if (dramaAuditStatus.value === 'approved') return '✅ 审核通过'
  if (dramaAuditStatus.value === 'rejected') return '❌ 审核未通过'
  if (dramaAuditStatus.value === 'pending') return '⏳ 待审核'
  if (dramaAuditStatus.value === 'reviewing') return '🔍 审核中'
  return '⏳ 审核中'
})

const step3StatusClass = computed(() => {
  if (dramaAuditStatus.value === 'approved' && dramaSignStatus.value === 'signed') return 'status-purple'
  if (dramaAuditStatus.value === 'approved') return 'status-green'
  if (dramaAuditStatus.value === 'rejected') return 'status-red'
  if (dramaAuditStatus.value === 'reviewing') return 'status-blue'
  return 'status-pending'
})

const step4Icon = computed(() => {
  if (dramaAuditStatus.value === 'rejected') return '❌'
  if (dramaAuditStatus.value === 'approved') return '✅'
  if (dramaAuditStatus.value === 'pending') return '⏳'
  return '🔍'
})

const step4Title = computed(() => {
  if (dramaAuditStatus.value === 'rejected') return '审核未通过'
  if (dramaAuditStatus.value === 'approved') return '审核通过'
  if (dramaAuditStatus.value === 'pending') return '等待审核'
  return '审核中'
})

const step4Desc = computed(() => {
  if (dramaAuditStatus.value === 'rejected') return '请根据审核意见修改后重新上传'
  if (dramaAuditStatus.value === 'approved') return '您的短剧已通过平台审核，可进入签约流程'
  if (dramaAuditStatus.value === 'pending') return '您的短剧已提交成功，请等待平台审核'
  return '平台正在审核您的短剧内容，请耐心等待'
})

const step4BadgeClass = computed(() => {
  if (dramaAuditStatus.value === 'rejected') return 'badge-red'
  if (dramaAuditStatus.value === 'approved') return 'badge-green'
  if (dramaAuditStatus.value === 'pending') return 'badge-orange'
  return 'badge-blue'
})

const step4BadgeText = computed(() => {
  if (dramaAuditStatus.value === 'rejected') return '❌ 审核未通过'
  if (dramaAuditStatus.value === 'approved') return '✅ 审核通过'
  if (dramaAuditStatus.value === 'pending') return '⏳ 待审核'
  return '🔍 审核中'
})

const step4Tip = computed(() => {
  if (dramaAuditStatus.value === 'approved') return '平台审核已完成，可前往下一步查看签约状态。'
  return '平台将在 1–3 个工作日内完成审核，审核通过后将进入签约流程。'
})

const step5Title = computed(() => {
  if (dramaSignStatus.value === 'signed') return '已签约'
  if (dramaSignStatus.value === 'pending') return '签约进行中'
  return '待签约'
})

const step5Desc = computed(() => {
  if (dramaSignStatus.value === 'signed') return '平台已完成签约，可继续补充作品发行资料'
  if (dramaSignStatus.value === 'pending') return '平台正在推进签约流程，请耐心等待'
  return '平台审核通过后，将由平台发起签约流程'
})

const step5SignBadgeClass = computed(() => {
  if (dramaSignStatus.value === 'signed') return 'badge-purple'
  if (dramaSignStatus.value === 'pending') return 'badge-orange'
  return 'badge-gray'
})

const step5SignBadgeText = computed(() => {
  if (dramaSignStatus.value === 'signed') return '🤝 已签约'
  if (dramaSignStatus.value === 'pending') return '⏳ 签约进行中'
  return '未签约'
})

function canOpenStep(stepNo: number) {
  return stepNo <= reachedStep.value
}

function openStep(stepNo: number) {
  if (!canOpenStep(stepNo)) return
  step.value = stepNo
}

function backToCurrentStep() {
  step.value = reachedStep.value
}

function fileNameFromUrl(url?: string) {
  if (!url) return ''
  const cleanUrl = url.split('?')[0]
  return decodeURIComponent(cleanUrl.substring(cleanUrl.lastIndexOf('/') + 1))
}

function materialByKey(key: string) {
  return materials.find((item) => item.key === key)
}

function normalizeProductionBudgetValue(value?: string | null) {
  const normalized = (value || '').trim()
  if (!normalized) return ''
  const map: Record<string, string> = {
    lt100: 'lt100',
    '小于100万': 'lt100',
    '小于 100 万': 'lt100',
    '100to300': '100to300',
    '100-300万': '100to300',
    '100 - 300 万': '100to300',
    '100到300万': '100to300',
    gt300: 'gt300',
    '300万以上': 'gt300',
    '300 万以上': 'gt300',
  }
  return map[normalized] || normalized
}

function applyUploadedMaterial(key: string, material: DramaSupplementMaterial) {
  uploadedFiles[key] = material
}

async function uploadMaterial(file: File, key: string) {
  if (isReadonlyStep.value) return
  const material = materialByKey(key)
  if (!material) return
  if (file.size > 20 * 1024 * 1024) {
    Message.warning('文件大小不能超过20MB')
    return
  }
  uploadingMaterials[key] = true
  try {
    const url = await uploadFile(file, 'drama-material')
    applyUploadedMaterial(key, {
      materialType: material.materialType,
      fileName: file.name,
      fileUrl: url,
      fileSize: file.size,
    })
    Message.success(`${material.label}上传成功`)
  } catch {
    Message.error(`${material.label}上传失败，请重试`)
  } finally {
    uploadingMaterials[key] = false
  }
}

// ── 状态 → 步骤映射 ──
function getStepFromDrama(d: DramaDetail): number {
  if (d.auditStatus === 'draft') return 1
  if (d.auditStatus === 'approved' && d.signStatus === 'signed') return 6
  if (d.auditStatus === 'approved') return 5
  return 4 // pending / reviewing / rejected
}

// ── 加载短剧（草稿编辑 / 详情查看） ──
onMounted(async () => {
  await loadCategoryOptions()
  const dramaId = route.query.dramaId ? Number(route.query.dramaId) : null
  if (!dramaId) return
  try {
    const detail = await getDrama(dramaId)
    currentDramaId.value = detail.dramaId
    currentDrama.value   = detail
    Object.assign(form, {
      title:                detail.title                || '',
      synopsis:             detail.synopsis             || '',
      totalEpisodes:        detail.totalEpisodes        || null,
      aiIdentifier:         detail.aiIdentifier         || '0',
      category:             detail.category             || '',
      dramaType:            detail.dramaType            ?? undefined,
      genderType:           detail.genderType === 'general' ? 'universal' : (detail.genderType || ''),
      paidAlias:            detail.paidAlias            || '',
      freeAlias:            detail.freeAlias            || '',
      coverUrl:             detail.coverUrl             || '',
      coverUrlH:            detail.coverUrlH            || '',
      netdiskLink:          detail.netdiskLink          || '',
      netdiskCode:          detail.netdiskCode          || '',
      netdiskNotes:         detail.netdiskNotes         || '',
      authType:             detail.authType             || '',
      totalDuration:        detail.totalDuration        ?? null,
      isFirstRelease:       detail.isFirstRelease       ?? null,
      firstReleaseTimeType: detail.firstReleaseTimeType ?? null,
      firstReleaseTime:     detail.firstReleaseTime     || '',
      freeTimeType:         detail.freeTimeType         ?? null,
      freeTime:             detail.freeTime             || '',
      authNature:           detail.authNature           ?? null,
      subLicenseRight:      detail.subLicenseRight      ?? null,
      rightsProtection:     detail.rightsProtection     ?? null,
      operationMode:        detail.operationMode        ?? null,
    })
    syncCategoryParent()
    parseTimeFields()
    uploadMethod.value = (detail.uploadMethod as 'direct' | 'baidu') === 'direct' ? 'baidu' : ((detail.uploadMethod as 'direct' | 'baidu') || 'baidu')
    step.value = getStepFromDrama(detail)
    reachedStep.value = step.value
    // 步骤6：回填补充信息
    if (step.value === 6) {
      try {
        const s = await getDramaSupplement(dramaId)
        if (s) {
          Object.assign(supp, {
            productionBudget:  normalizeProductionBudgetValue(s.productionBudget),
            productionCompany: s.productionCompany || '',
            producer:          s.producer          || '',
            director:          s.director          || '',
            editor:            s.editor            || '',
            plotNotes:         s.plotNotes         || '',
            synopsis:          s.synopsis          || '',
          })
          if (s.actors && s.actors.length > 0) {
            actors.value = s.actors
          }
          if (s.platforms) {
            platforms.value = s.platforms.split(',').filter(Boolean)
          }
          if (s.materials?.length) {
            s.materials.forEach((item) => {
              const material = materials.find((mat) => mat.materialType === item.materialType)
              if (!material) return
              applyUploadedMaterial(material.key, item)
            })
          } else {
            if (s.costTableUrl) {
              applyUploadedMaterial('costTable', { materialType: 'cost_ratio', fileUrl: s.costTableUrl, fileName: fileNameFromUrl(s.costTableUrl) })
            }
            if (s.rightsDeclUrl) {
              applyUploadedMaterial('rightsDecl', { materialType: 'rights_declaration', fileUrl: s.rightsDeclUrl, fileName: fileNameFromUrl(s.rightsDeclUrl) })
            }
            if (s.productionProofUrl) {
              applyUploadedMaterial('productionProof', { materialType: 'production_proof', fileUrl: s.productionProofUrl, fileName: fileNameFromUrl(s.productionProofUrl) })
            }
            if (s.copyrightProofUrl) {
              applyUploadedMaterial('copyrightProof', { materialType: 'copyright_proof', fileUrl: s.copyrightProofUrl, fileName: fileNameFromUrl(s.copyrightProofUrl) })
            }
          }
        }
      } catch { /* 无补充信息时静默忽略 */ }
    }
  } catch {
    Message.error('加载失败，请重试')
  }
})

watch(selectedCategoryParentId, (parentId, oldParentId) => {
  if (oldParentId === undefined || parentId === oldParentId) return
  form.category = ''
})

watch(() => form.category, () => {
  syncCategoryParent()
})

async function loadCategoryOptions() {
  try {
    categoryOptions.value = await listDramaCategoryTags()
  } catch (error) {
    console.error(error)
    Message.error('分类加载失败')
  }
}

function syncCategoryParent() {
  if (!form.category || !categoryOptions.value.length) return
  const categoryId = Number(form.category)
  const parent = categoryOptions.value.find((item) => item.children?.some((child) => child.id === categoryId))
  if (parent) selectedCategoryParentId.value = parent.id
}

// ── 封面图上传 ──
function triggerUpload(field: 'coverUrl' | 'coverUrlH') {
  if (isReadonlyStep.value) return
  currentCoverField.value = field
  fileInputRef.value?.click()
}

async function onFileChange(e: Event) {
  if (isReadonlyStep.value) return
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  if (file.size > 5 * 1024 * 1024) { Message.warning('图片大小不能超过5MB'); return }
  const field = currentCoverField.value
  uploading[field] = true
  try {
    const url = await uploadFile(file, 'cover')
    form[field] = url
  } catch {
    Message.error('封面图上传失败，请重试')
  } finally {
    uploading[field] = false
    ;(e.target as HTMLInputElement).value = ''
  }
}

// ── 视频选择 ──
function triggerVideoUpload() {
  if (isReadonlyStep.value) return
  videoInputRef.value?.click()
}

function onVideoChange(e: Event) {
  if (isReadonlyStep.value) return
  const files = Array.from((e.target as HTMLInputElement).files ?? [])
  episodes.value.push(...files)
  ;(e.target as HTMLInputElement).value = ''
}

function onDrop(e: DragEvent) {
  if (isReadonlyStep.value) return
  const files = Array.from(e.dataTransfer?.files ?? []).filter(f => f.type.startsWith('video/'))
  episodes.value.push(...files)
}

function removeEp(i: number) {
  if (isReadonlyStep.value) return
  episodes.value.splice(i, 1)
}

function fmtSize(bytes: number) {
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(0) + ' KB'
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
}

// ── 步骤1 → 步骤2 验证 ──
function goStep2() {
  if (isReadonlyStep.value) return
  if (!form.title.trim())        { Message.warning('请填写作品名称'); return }
  if (!form.totalEpisodes)       { Message.warning('请填写承诺总集数'); return }
  if (!form.category)            { Message.warning('请选择作品分类'); return }
  if (!form.dramaType)           { Message.warning('请选择短剧类型'); return }
  if (!form.genderType)          { Message.warning('请选择男女频'); return }
  if (!form.aiIdentifier)        { Message.warning('请选择是否AI作品'); return }
  if (form.isFirstRelease === null) { Message.warning('请选择是否首发'); return }
  if (form.isFirstRelease === 1 && !form.firstReleaseTimeType) { Message.warning('请选择首发时间类型'); return }
  if (form.isFirstRelease === 1 && form.firstReleaseTimeType === 2 && !form.firstReleaseTime) { Message.warning('请填写首发指定时间'); return }
  if (form.freeTimeType === null) { Message.warning('请选择转免时间类型'); return }
  if (form.freeTimeType === 2 && !form.freeTime) { Message.warning('请填写转免指定时间'); return }
  if (!form.synopsis.trim())     { Message.warning('请填写作品简介'); return }
  if (!form.authType)            { Message.warning('请选择合同类型'); return }
  if (!form.authNature)          { Message.warning('请选择授权性质'); return }
  if (!form.operationMode)       { Message.warning('请选择运营模式'); return }
  if (!form.subLicenseRight)     { Message.warning('请选择转授权权利'); return }
  if (!form.rightsProtection)    { Message.warning('请选择维权权利'); return }
  if (!form.coverUrl)            { Message.warning('请上传横版封面图'); return }
  if (!form.coverUrlH)           { Message.warning('请上传竖版封面图'); return }
  step.value = 2
  reachedStep.value = Math.max(reachedStep.value, 2)
}

function buildPayload() {
  return {
    title:                form.title,
    synopsis:             form.synopsis,
    totalEpisodes:        form.totalEpisodes ?? undefined,
    aiIdentifier:         form.aiIdentifier,
    category:             form.category,
    dramaType:            form.dramaType,
    genderType:           form.genderType,
    paidAlias:            form.paidAlias    || undefined,
    freeAlias:            form.freeAlias    || undefined,
    coverUrl:             form.coverUrl     || undefined,
    coverUrlH:            form.coverUrlH    || undefined,
    uploadMethod:         uploadMethod.value,
    netdiskLink:          form.netdiskLink  || undefined,
    netdiskCode:          form.netdiskCode  || undefined,
    netdiskNotes:         form.netdiskNotes || undefined,
    authType:             form.authType     || undefined,
    totalDuration:        form.totalDuration        ?? undefined,
    isFirstRelease:       form.isFirstRelease       ?? undefined,
    firstReleaseTimeType: form.firstReleaseTimeType ?? undefined,
    firstReleaseTime:     (form.isFirstRelease === 1 && form.firstReleaseTimeType === 2 && form.firstReleaseTime) ? form.firstReleaseTime : undefined,
    freeTimeType:         form.freeTimeType         ?? undefined,
    freeTime:             (form.freeTimeType === 2 && form.freeTime) ? form.freeTime : undefined,
    authNature:           form.authNature           ?? undefined,
    subLicenseRight:      form.subLicenseRight      ?? undefined,
    rightsProtection:     form.rightsProtection     ?? undefined,
    operationMode:        form.operationMode        ?? undefined,
  }
}

// ── 保存草稿 ──
function validateStep(): boolean {
  if (step.value === 1) {
    if (!form.title.trim())    { Message.warning('请填写作品名称'); return false }
    if (!form.totalEpisodes)   { Message.warning('请填写承诺总集数'); return false }
    if (!form.category)        { Message.warning('请选择作品分类'); return false }
    if (!form.genderType)      { Message.warning('请选择男女频'); return false }
    if (!form.synopsis.trim()) { Message.warning('请填写作品简介'); return false }
    if (!form.coverUrl)        { Message.warning('请上传横版封面图'); return false }
    if (!form.coverUrlH)       { Message.warning('请上传竖版封面图'); return false }
  }
  if (step.value === 2) {
    if (uploadMethod.value === 'baidu' && !form.netdiskLink.trim()) {
      Message.warning('请填写百度网盘分享链接')
      return false
    }
  }
  return true
}

async function saveDraft() {
  if (isReadonlyStep.value) return
  if (!validateStep()) return
  savingDraft.value = true
  try {
    const id = await saveDramaDraft({
      ...buildPayload(),
      dramaId: currentDramaId.value ?? undefined,
    })
    currentDramaId.value = id
    Message.success('草稿已保存')
    router.push('/portal/dramas')
  } catch {
    Message.error('保存草稿失败，请重试')
  } finally {
    savingDraft.value = false
  }
}

// ── 提交审核 ──
async function handleSubmit() {
  if (isReadonlyStep.value) return
  if (uploadMethod.value === 'baidu' && !form.netdiskLink.trim()) {
    Message.warning('请填写百度网盘分享链接')
    return
  }
  submitting.value = true
  try {
    if (currentDramaId.value) {
      await submitDraft(currentDramaId.value, buildPayload())
    } else {
      await createDrama(buildPayload())
    }
    step.value = 3
    reachedStep.value = Math.max(reachedStep.value, 3)
  } catch {
    Message.error('提交失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

// ── 继续上传 ──
function resetAndUploadAnother() {
  selectedCategoryParentId.value = undefined
  Object.assign(form, {
    title: '', synopsis: '', totalEpisodes: null, aiIdentifier: '0',
    category: '', dramaType: undefined, genderType: 'universal', paidAlias: '', freeAlias: '',
    coverUrl: '', coverUrlH: '', netdiskLink: '', netdiskCode: '', netdiskNotes: '',
    authType: '', totalDuration: null, isFirstRelease: null, firstReleaseTimeType: null,
    firstReleaseTime: '', freeTimeType: null, freeTime: '',
    authNature: null, subLicenseRight: null, rightsProtection: null, operationMode: null,
  })
  episodes.value = []
  uploadMethod.value = 'baidu'
  currentDramaId.value = null
  reachedStep.value = 1
  step.value = 1
}
</script>

<style scoped>
.upload-page {
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', sans-serif;
  font-size: 14px;
  color: #1d2129;
  width: 100%;
  max-width: none;
  min-width: 0;
  box-sizing: border-box;
  margin: 0 auto;
}

/* 步骤条 */
.steps-card {
  background: #fff;
  border: 1px solid #e5e6eb;
  border-radius: 8px;
  padding: 14px 18px 18px;
  margin-bottom: 14px;
}
.steps-bar {
  display: flex;
  align-items: flex-start;
  position: relative;
}
.step-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  text-align: center;
}
.step-item.clickable {
  cursor: pointer;
}
.step-item.clickable:hover .step-label,
.step-item.clickable:hover .step-sub {
  color: #165dff;
}
.step-dot {
  width: 28px; height: 28px; border-radius: 50%;
  border: 2px solid #e5e6eb; background: #fff;
  display: flex; align-items: center; justify-content: center;
  font-size: 12px; font-weight: 700; color: #86909c;
  margin-bottom: 6px; position: relative; z-index: 1;
}
.step-dot.now  { border-color: #165dff; background: #165dff; color: #fff; }
.step-dot.done { border-color: #00b42a; background: #00b42a; color: #fff; }
.step-dot.dim  { opacity: .45; }
.step-label    { font-size: 12px; font-weight: 600; color: #86909c; }
.step-label.now { color: #165dff; }
.step-label.dim { opacity: .5; }
.step-sub      { font-size: 11px; color: #c9cdd4; margin-top: 2px; }
.step-sub.dim  { opacity: .5; }
.step-line {
  position: absolute; top: 13px; left: 50%; right: -50%;
  height: 2px; background: #e5e6eb; z-index: 0;
}
.step-line.done { background: #00b42a; }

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
  pointer-events: none;
}

.readonly-panel input,
.readonly-panel textarea,
.readonly-panel select {
  background: #f7f8fa !important;
  color: #4e5969 !important;
}

/* 表单卡片 */
.form-card {
  background: #fff;
  border: 1px solid #e5e6eb;
  border-radius: 8px;
  overflow: hidden;
}
.card-hd {
  display: flex; align-items: center; gap: 12px;
  padding: 14px 18px; border-bottom: 1px solid #f0f0f0;
}
.hd-icon {
  width: 36px; height: 36px; border-radius: 8px;
  background: #e8f3ff; display: flex; align-items: center;
  justify-content: center; font-size: 18px; flex-shrink: 0;
}
.hd-title { font-size: 14px; font-weight: 600; }
.hd-desc  { font-size: 12px; color: #86909c; margin-top: 2px; }
.blue { color: #165dff; font-weight: 600; }

.form-body { padding: 18px; }

/* section 标签 */
.section-label {
  font-size: 13px; font-weight: 700; color: #1d2129;
  margin-bottom: 14px; padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}

/* 表单网格 */
.form-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.fi { display: flex; flex-direction: column; gap: 6px; }
.fi.span-2 { grid-column: span 2; }
.fi label { font-size: 13px; font-weight: 500; color: #1d2129; }
.req { color: #f53f3f; }
.opt { font-size: 11px; color: #86909c; font-weight: 400; }

.input-wrap { position: relative; display: flex; align-items: center; }
.fi-input {
  flex: 1;
  height: 36px; border: 1px solid #e5e6eb; border-radius: 6px;
  padding: 0 12px; font-size: 13px; font-family: inherit;
  outline: none; background: #fff; transition: border-color .15s;
}
.fi-input:focus { border-color: #165dff; }
.char-limit  { position: absolute; right: 8px; font-size: 11px; color: #c9cdd4; }
.input-suffix {
  margin-left: 6px; font-size: 13px; color: #86909c; white-space: nowrap;
}

.fi-select {
  height: 36px; border: 1px solid #e5e6eb; border-radius: 6px;
  padding: 0 12px; font-size: 13px; font-family: inherit;
  outline: none; background: #fff; transition: border-color .15s;
}
.fi-select:focus { border-color: #165dff; }

.fi-textarea {
  border: 1px solid #e5e6eb; border-radius: 6px;
  padding: 8px 12px; font-size: 13px; font-family: inherit;
  outline: none; resize: vertical; transition: border-color .15s; line-height: 1.6;
}
.fi-textarea:focus { border-color: #165dff; }
.char-count { font-size: 11px; color: #c9cdd4; text-align: right; }

/* 单选按钮组 */
.radio-group { display: flex; gap: 10px; }
.radio-item {
  display: flex; align-items: center; gap: 6px;
  padding: 6px 14px; border: 1px solid #e5e6eb; border-radius: 6px;
  cursor: pointer; font-size: 13px; color: #4e5969;
  transition: all .15s; user-select: none;
}
.radio-item.active { border-color: #165dff; background: #e8f3ff; color: #165dff; font-weight: 600; }
.radio-input { display: none; }

/* 封面图 */
.cover-row { display: flex; gap: 24px; }
.cover-item { display: flex; flex-direction: column; gap: 6px; }
.cover-label { font-size: 13px; font-weight: 500; color: #1d2129; }
.cover-upload {
  width: 112px; height: 160px;
  border: 1.5px dashed #c8d8ff; border-radius: 6px;
  background: #f5f8ff;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  cursor: pointer; position: relative; transition: all .2s;
  background-size: cover; background-position: center;
}
.cover-upload:hover { border-color: #165dff; background: #eef3ff; }
.cover-upload.has-img { border-color: #165dff; }
.cover-v { width: 100px; height: 150px; }
.cover-icon { font-size: 24px; }
.cover-hint { font-size: 12px; color: #86909c; margin-top: 4px; }
.cover-ratio { font-size: 11px; color: #c9cdd4; margin-top: 2px; }
.cover-loading {
  position: absolute; inset: 0; background: rgba(255,255,255,.8);
  display: flex; align-items: center; justify-content: center;
  font-size: 12px; color: #165dff;
}
.cover-tip { font-size: 11px; color: #c9cdd4; max-width: 112px; line-height: 1.5; }

/* 底部按钮 */
.form-footer {
  display: flex; align-items: center; justify-content: space-between;
  padding: 14px 18px; border-top: 1px solid #f0f0f0;
}
.footer-right { display: flex; gap: 10px; }
.btn-default {
  padding: 8px 20px; border: 1px solid #e5e6eb; border-radius: 6px;
  background: #fff; font-size: 13px; color: #1d2129; cursor: pointer; font-family: inherit;
}
.btn-default:hover { border-color: #165dff; color: #165dff; }
.btn-outline {
  padding: 8px 20px; border: 1px solid #165dff; border-radius: 6px;
  background: #fff; font-size: 13px; color: #165dff; cursor: pointer; font-family: inherit;
}
.btn-outline:hover { background: #e8f3ff; }
.btn-primary {
  padding: 8px 22px; border: none; border-radius: 6px;
  background: #165dff; color: #fff; font-size: 13px; font-weight: 600;
  cursor: pointer; font-family: inherit;
}
.btn-primary:hover { background: #4080ff; }
.btn-primary:disabled { opacity: .6; cursor: not-allowed; }

/* 上传方式选择 */
.upload-type-group { display: flex; gap: 12px; margin-bottom: 20px; }
.upload-type-item {
  display: flex; align-items: center; gap: 10px;
  padding: 12px 20px; border: 2px solid #e5e6eb; border-radius: 8px;
  cursor: pointer; flex: 0 0 auto; min-width: 180px; transition: all .15s;
}
.upload-type-item.active { border-color: #165dff; background: #f0f5ff; }
.upload-type-item.disabled { cursor: not-allowed; opacity: .6; pointer-events: none; }
.type-name-row { display: flex; align-items: center; gap: 6px; }
.type-name-dim { color: #86909c !important; }
.type-tag-disabled {
  font-size: 10px; padding: 1px 6px; border-radius: 3px;
  background: #f2f3f5; color: #86909c; border: 1px solid #e5e6eb;
  white-space: nowrap; font-weight: 500;
}
.type-radio {
  width: 16px; height: 16px; border-radius: 50%;
  border: 2px solid #c9cdd4; background: #fff;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
  transition: all .15s;
}
.type-radio.active { border-color: #165dff; background: #165dff; }
.type-radio-dot { width: 6px; height: 6px; border-radius: 50%; background: #fff; }
.type-name { font-size: 13px; font-weight: 600; color: #1d2129; }
.upload-type-item.active .type-name { color: #165dff; }
.type-sub { font-size: 11px; color: #86909c; margin-top: 1px; }

/* 拖拽区 */
.drop-zone {
  border: 2px dashed #c8d8ff; border-radius: 8px;
  background: #f5f8ff; padding: 32px; text-align: center;
  margin-bottom: 16px; cursor: pointer; transition: all .2s;
}
.drop-zone:hover { border-color: #165dff; background: #eef3ff; }
.drop-icon { font-size: 36px; margin-bottom: 10px; }
.drop-text { font-size: 14px; color: #333; margin-bottom: 4px; }
.drop-sub  { font-size: 12px; color: #999; margin-bottom: 3px; }
.drop-tip  { font-size: 12px; color: #f5a623; }
.link { color: #165dff; text-decoration: underline; cursor: pointer; }

/* 剧集列表 */
.no-episodes { padding: 16px; text-align: center; }
.ep-bar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
.ep-bar-title { font-size: 13px; font-weight: 600; color: #1d2129; }
.ep-bar-count { font-size: 12px; color: #86909c; }
.ep-head {
  display: grid; grid-template-columns: 60px 1fr 80px 100px 60px;
  padding: 8px 12px; background: #fafafa; border: 1px solid #f0f0f0;
  border-radius: 6px 6px 0 0; font-size: 12px; color: #86909c;
}
.ep-row {
  display: grid; grid-template-columns: 60px 1fr 80px 100px 60px;
  padding: 10px 12px; border: 1px solid #f0f0f0; border-top: none;
  align-items: center; background: #fff;
}
.ep-row:last-child { border-radius: 0 0 6px 6px; }
.ep-num  { font-size: 13px; font-weight: 600; color: #333; }
.ep-name { font-size: 12px; color: #333; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.ep-size { font-size: 12px; color: #666; }
.ep-status { font-size: 11px; padding: 2px 8px; border-radius: 3px; }
.ep-status.pending { border: 1px solid #e0e0e0; color: #999; background: #fafafa; }
.link-red { font-size: 12px; color: #f53f3f; cursor: pointer; }
.link-red:hover { text-decoration: underline; }

/* 百度网盘区 */
.baidu-box {
  border: 1px solid #e5e6eb; border-radius: 8px;
  padding: 20px; background: #fff;
}
.baidu-hd {
  display: flex; align-items: flex-start; gap: 10px; margin-bottom: 16px;
}
.baidu-title { font-size: 14px; font-weight: 600; color: #1d2129; }
.baidu-sub   { font-size: 12px; color: #86909c; margin-top: 2px; }
.baidu-warn  {
  margin-top: 12px; padding: 10px 14px;
  background: #fffbe6; border-left: 3px solid #faad14;
  border-radius: 4px; font-size: 12px; color: #ad6800;
}

/* 成功页 */
.success-card {
  background: #fff; border: 1px solid #e5e6eb; border-radius: 8px;
  padding: 60px 40px; text-align: center;
}
.success-card-centered {
  width: 100%;
  max-width: none;
  margin: 0;
  box-sizing: border-box;
}

/* ── 详情视图（步骤4/5/6）── */
.detail-wrap {
  display: flex; gap: 24px; align-items: flex-start;
}
.detail-cover {
  flex-shrink: 0; width: 90px;
}
.detail-cover-img {
  width: 90px; height: 130px; border-radius: 6px;
  background-size: cover; background-position: center top;
  border: 1px solid #e5e6eb;
}
.detail-cover-placeholder {
  width: 90px; height: 130px; border-radius: 6px;
  background: linear-gradient(145deg,#1a4080,#4d88e0);
  display: flex; align-items: center; justify-content: center; font-size: 28px;
}
.detail-info { flex: 1; }
.di-title {
  font-size: 16px; font-weight: 700; color: #1d2129; margin-bottom: 12px;
}
.di-row {
  display: flex; align-items: center; justify-content: space-between;
  padding: 7px 0; border-bottom: 1px solid #f5f5f5; font-size: 13px;
}
.di-row:last-child { border-bottom: none; }
.di-lbl { color: #86909c; }
.di-badge {
  font-size: 12px; padding: 2px 10px; border-radius: 3px; border: 1px solid; font-weight: 500;
}
.badge-orange { background:#fff7e8; color:#ff7d00; border-color:#ffd591; }
.badge-blue   { background:#e8f3ff; color:#165dff; border-color:#bedaff; }
.badge-green  { background:#e8ffea; color:#00b42a; border-color:#b7eb8f; }
.badge-red    { background:#ffece8; color:#f53f3f; border-color:#ffb0ad; }
.badge-purple { background:#f5e8ff; color:#7816ff; border-color:#d3adf7; }
.badge-gray   { background:#f2f3f5; color:#86909c; border-color:#e5e6eb; }

/* 审核提示 / 拒绝框 / 签约框 */
.audit-tip {
  margin-top: 20px; padding: 12px 16px;
  background: #f0f9ff; border-left: 3px solid #165dff;
  border-radius: 4px; font-size: 12px; color: #4e5969;
}
.reject-box {
  margin-top: 20px; padding: 16px;
  background: #fff9f9; border: 1px solid #ffccc7; border-radius: 8px;
}
.reject-title { font-size: 14px; font-weight: 600; color: #f53f3f; margin-bottom: 6px; }
.reject-desc  { font-size: 13px; color: #86909c; }
.sign-prompt {
  margin-top: 20px; padding: 16px;
  background: #f6ffed; border: 1px solid #b7eb8f; border-radius: 8px;
  display: flex; align-items: center; gap: 12px; font-size: 13px; color: #1d2129;
}
.signed-box {
  margin-top: 20px; padding: 16px;
  background: #f9f0ff; border: 1px solid #d3adf7; border-radius: 8px;
  display: flex; align-items: center; gap: 12px; font-size: 13px; color: #1d2129;
}
.success-icon  { font-size: 48px; margin-bottom: 16px; }
.success-title { font-size: 20px; font-weight: 700; color: #1d2129; margin-bottom: 8px; }
.success-desc  { font-size: 13px; color: #86909c; line-height: 1.8; margin-bottom: 24px; }
.success-info {
  background: #f7f8fa; border-radius: 8px;
  padding: 16px 20px; text-align: left; margin-bottom: 24px;
}
.si-row { display: flex; gap: 12px; font-size: 13px; color: #666; padding: 4px 0; }
.si-lbl { width: 70px; flex-shrink: 0; color: #86909c; }
.status-pending { color: #faad14; font-weight: 600; }
.status-blue { color: #165dff; font-weight: 600; }
.status-green { color: #00b42a; font-weight: 600; }
.status-red { color: #f53f3f; font-weight: 600; }
.status-purple { color: #7816ff; font-weight: 600; }
.success-btns { display: flex; gap: 12px; justify-content: center; }

/* ── 步骤1 表单行布局 ── */
.form-body { padding: 24px 32px 32px; }
.s-hd {
  font-size: 15px; font-weight: 700; color: #1a1a2e;
  margin-bottom: 16px;
}
.fr {
  display: flex; align-items: center;
  margin-bottom: 16px;
}
.fr-lbl {
  width: 110px; flex-shrink: 0;
  text-align: right; padding-right: 16px;
  font-size: 13px; color: #333; line-height: 1.5;
}
.fr-val {
  flex: 1; display: flex; flex-direction: column; gap: 8px;
}

/* 输入框 */
.inp-box {
  display: flex; align-items: center;
  background: #f7f8fa; border: 1px solid #e8e8e8; border-radius: 6px;
  overflow: hidden; transition: border-color .15s;
}
.inp-box:focus-within { border-color: #165dff; background: #fff; }
.fr-input {
  flex: 1; border: none; outline: none;
  padding: 9px 12px; font-size: 13px;
  background: transparent; color: #333; font-family: inherit;
}
.inp-cnt {
  font-size: 12px; color: #bbb; padding: 0 12px; white-space: nowrap; flex-shrink: 0;
}
.inp-unit {
  font-size: 13px; color: #666; padding: 8px 14px;
  border-left: 1px solid #e8e8e8; background: #f0f0f0;
  white-space: nowrap; flex-shrink: 0;
}

/* 文本域 */
.ta-box {
  background: #f7f8fa; border: 1px solid #e8e8e8; border-radius: 6px;
  padding: 10px 12px; transition: border-color .15s;
}
.ta-box:focus-within { border-color: #165dff; background: #fff; }
.fr-textarea {
  width: 100%; border: none; outline: none;
  background: transparent; font-size: 13px; color: #333;
  resize: none; font-family: inherit; line-height: 1.7;
  box-sizing: border-box;
}
.ta-cnt { text-align: right; font-size: 12px; color: #bbb; margin-top: 4px; }

/* 下拉框 */
.sel-box {
  display: flex; align-items: center;
  background: #f7f8fa; border: 1px solid #e8e8e8; border-radius: 6px;
  overflow: hidden; transition: border-color .15s;
}
.category-select { max-width: 420px; }
.sel-box:focus-within { border-color: #165dff; background: #fff; }
.fr-select {
  flex: 1; border: none; outline: none;
  padding: 9px 12px; font-size: 13px;
  background: transparent; color: #333;
  appearance: none; cursor: pointer; font-family: inherit;
}
.sel-caret {
  font-size: 14px; color: #999; padding: 0 12px;
  pointer-events: none; flex-shrink: 0;
}

/* 日期输入 */
.fr-date {
  position: relative;
  margin-top: 0;
  width: 100%; max-width: 420px;
  border: 1px solid #e8e8e8; border-radius: 6px;
  padding: 9px 12px; font-size: 13px; color: #333;
  outline: none; background: #f7f8fa;
  box-sizing: border-box; font-family: inherit;
  transition: border-color .15s;
  cursor: pointer;
}
.fr-date:focus { border-color: #165dff; background: #fff; }
/* 将日历图标拉伸覆盖整个输入框，点击任意位置均可打开选择器 */
.fr-date::-webkit-calendar-picker-indicator {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  width: auto; height: auto;
  opacity: 0;
  cursor: pointer;
}

/* 提示文字 */
.fr-hint {
  font-size: 12px; color: #999; line-height: 1.7; max-width: 560px;
}

/* 单选组 (男女频 / AI作品) */
.fr-radio-group { display: flex; gap: 24px; }
.fr-radio {
  display: flex; align-items: center; gap: 8px;
  cursor: pointer; font-size: 13px; color: #333; user-select: none;
}
.fr-radio input[type="radio"] { display: none; }
.fr-radio::before {
  content: '';
  width: 16px; height: 16px; border-radius: 50%;
  border: 2px solid #d9d9d9; flex-shrink: 0;
  display: inline-block; vertical-align: middle;
  transition: all .15s;
}
.fr-radio.active::before {
  border-color: #165dff; background: #165dff;
  box-shadow: inset 0 0 0 3px #fff;
}

/* 封面图缩略图 */
.cover-thumb {
  flex-shrink: 0;
  border: 1.5px dashed #c8d8ff; border-radius: 6px;
  background: #f5f8ff;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  cursor: pointer; position: relative; transition: all .2s;
  background-size: cover; background-position: center;
}
.cover-thumb:hover { border-color: #165dff; background: #eef3ff; }
.cover-thumb.has-img { border-color: #165dff; border-style: solid; }
.cover-thumb-h { width: 112px; height: 160px; }
.cover-thumb-v { width: 100px; height: 150px; }
.ct-icon { font-size: 22px; }
.ct-txt  { font-size: 12px; color: #86909c; margin-top: 4px; }
.ct-loading {
  position: absolute; inset: 0; background: rgba(255,255,255,.8);
  display: flex; align-items: center; justify-content: center;
  font-size: 12px; color: #165dff;
}
.cover-req {
  font-size: 12px; color: #666; line-height: 2.1; padding-top: 8px;
}

/* ── 步骤6 补充信息 ── */
.s6-success-tip {
  display: flex; align-items: center; gap: 12px;
  background: #f6ffed; border: 1px solid #b7eb8f;
  border-radius: 8px; padding: 14px 18px; margin-bottom: 20px;
}
.s6-section {
  border: 1px solid #e5e6eb; border-radius: 10px;
  overflow: hidden; margin-bottom: 16px;
}
.s6-sec-hd {
  padding: 13px 20px; background: #fafafa;
  border-bottom: 1px solid #e5e6eb;
  font-size: 14px; font-weight: 700; color: #1a1a2e;
}
.s6-sec-body { padding: 16px 20px; }
.s6-lbl {
  font-size: 13px; color: #555; margin-bottom: 6px;
}
.s6-grid {
  display: grid; grid-template-columns: 1fr 1fr; gap: 14px;
}
.s6-full { grid-column: 1 / -1; }
.s6-input {
  width: 100%; box-sizing: border-box;
  border: 1px solid #e5e6eb; border-radius: 6px;
  padding: 8px 10px; font-size: 13px; outline: none;
  background: #f7f8fa; font-family: inherit; color: #333;
}
.s6-input:focus { border-color: #165dff; background: #fff; }
.s6-textarea {
  width: 100%; box-sizing: border-box;
  border: 1px solid #e5e6eb; border-radius: 6px;
  padding: 10px 12px; font-size: 13px; outline: none;
  background: #f7f8fa; font-family: inherit; color: #333;
  resize: vertical; line-height: 1.6;
}
.s6-textarea:focus { border-color: #165dff; background: #fff; }
.s6-actor-row {
  display: flex; align-items: flex-end; gap: 10px; margin-bottom: 10px;
}
.s6-actor-row > div:first-child { flex: 1; }
.s6-del-btn {
  flex-shrink: 0; width: 32px; height: 32px; margin-bottom: 0;
  border: 1px solid #ffccc7; border-radius: 6px;
  background: #fff2f0; color: #ff4d4f;
  font-size: 18px; cursor: pointer;
  display: flex; align-items: center; justify-content: center;
}
.s6-add-btn {
  padding: 7px 16px;
  border: 1px dashed #165dff; border-radius: 6px;
  background: #f0f5ff; color: #165dff;
  font-size: 13px; cursor: pointer; font-family: inherit;
}
.s6-add-btn:hover { background: #e8f0ff; }
.s6-platforms { display: flex; flex-wrap: wrap; gap: 10px; }
.s6-plat-label {
  display: flex; align-items: center; gap: 7px;
  padding: 8px 16px; border-radius: 6px; cursor: pointer;
  font-size: 13px; border: 1px solid #e5e6eb;
  background: #fff; color: #333; user-select: none;
  transition: all .15s;
}
.s6-plat-label.active {
  border-color: #165dff; background: #f0f5ff; color: #165dff; font-weight: 500;
}
.s6-upload-area {
  display: flex; flex-direction: column; align-items: center;
  border: 2px dashed #e5e6eb; border-radius: 8px;
  padding: 18px; text-align: center;
  background: #fafafa; cursor: pointer;
  transition: border-color .15s, background .15s;
}
.s6-upload-area:hover {
  border-color: #165dff; background: #f0f5ff;
}
</style>
