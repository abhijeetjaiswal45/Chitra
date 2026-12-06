/**
 * CHITRA - Content Transformation Platform
 * Pure Vanilla JavaScript Application Logic
 */

(function () {
  'use strict';

  // API Base Resolution (Works seamlessly whether served from Spring Boot on :8000 or standalone)
  const API_BASE = window.location.origin.includes(':8000')
    ? window.location.origin
    : 'http://localhost:8000';

  // Available deliverable formats
  const AVAILABLE_FORMATS = [
    { id: 'presentation', label: 'Presentation (Slides + Notes)' },
    { id: 'advisory', label: 'Security Advisory (PDF)' },
    { id: 'executive_summary', label: 'Executive Summary' },
    { id: 'infographic', label: 'Infographic & Metrics' },
    { id: 'linkedin', label: 'LinkedIn Post' },
    { id: 'twitter', label: 'Twitter / X Post' },
    { id: 'visual', label: 'Threat Visual Graphic' },
  ];

  // Application State
  const state = {
    modelMode: 'offline', // 'offline' | 'online'
    inputMode: 'upload',   // 'upload' | 'prompt'
    isExpanded: false,
    documents: [],         // Array of { id, title, size, file }
    selectedDocId: null,
    config: {
      tone: 'Executive Briefing',
      targetAudience: 'Common Public',
      classificationTier: 'PUBLIC',
      documentType: 'Auto-Detect (AI)',
      deliverableFormats: [
        'presentation',
        'advisory',
        'executive_summary',
        'infographic',
        'linkedin',
        'twitter',
        'visual',
      ],
    },
    isProcessing: false,
    resultsData: null,
    carouselItems: [],
    carouselIndex: 0,
    slideModalIndex: 0,
    abortController: null,
    progressTimer: null,
    progressVal: 0,
    startTime: null,
  };

  // DOM Elements Cache
  const elements = {
    // Header
    modelOfflineBtn: document.getElementById('modelOfflineBtn'),
    modelOnlineBtn: document.getElementById('modelOnlineBtn'),
    openInfoBtn: document.getElementById('openInfoBtn'),

    // Alert
    alertBanner: document.getElementById('alertBanner'),
    alertMessageText: document.getElementById('alertMessageText'),
    closeAlertBtn: document.getElementById('closeAlertBtn'),

    // Hero Section
    expandToggleBtn: document.getElementById('expandToggleBtn'),
    heroCard: document.getElementById('heroCard'),
    modeUploadBtn: document.getElementById('modeUploadBtn'),
    modePromptBtn: document.getElementById('modePromptBtn'),
    fileInput: document.getElementById('fileInput'),
    uploadModeContainer: document.getElementById('uploadModeContainer'),
    promptModeContainer: document.getElementById('promptModeContainer'),
    dropzoneEmpty: document.getElementById('dropzoneEmpty'),
    docsGrid: document.getElementById('docsGrid'),
    promptTextarea: document.getElementById('promptTextarea'),
    addMoreFilesBtn: document.getElementById('addMoreFilesBtn'),
    openConfigBtn: document.getElementById('openConfigBtn'),
    proceedBtn: document.getElementById('proceedBtn'),
    proceedBtnText: document.getElementById('proceedBtnText'),

    // Pipeline Tracker
    pipelineTrackerSection: document.getElementById('pipelineTrackerSection'),
    trackerStageTitle: document.getElementById('trackerStageTitle'),
    trackerStageSub: document.getElementById('trackerStageSub'),
    cancelPipelineBtn: document.getElementById('cancelPipelineBtn'),
    completeBadge: document.getElementById('completeBadge'),
    completeTimeText: document.getElementById('completeTimeText'),
    progressBarFill: document.getElementById('progressBarFill'),
    progressPercentText: document.getElementById('progressPercentText'),

    // Carousel
    carouselSection: document.getElementById('carouselSection'),
    deliverablesCountBadge: document.getElementById('deliverablesCountBadge'),
    carouselHeadingBadge: document.getElementById('carouselHeadingBadge'),
    carouselTypeBadge: document.getElementById('carouselTypeBadge'),
    carouselIndexCounter: document.getElementById('carouselIndexCounter'),
    carouselItemTitle: document.getElementById('carouselItemTitle'),
    carouselItemDesc: document.getElementById('carouselItemDesc'),
    carouselActionBtn: document.getElementById('carouselActionBtn'),
    carouselDots: document.getElementById('carouselDots'),
    carouselPrevBtn: document.getElementById('carouselPrevBtn'),
    carouselNextBtn: document.getElementById('carouselNextBtn'),

    // Artifact Section
    artifactSection: document.getElementById('artifactSection'),
    artifactModelBadge: document.getElementById('artifactModelBadge'),
    artifactTierBadge: document.getElementById('artifactTierBadge'),
    artifactMainTitle: document.getElementById('artifactMainTitle'),
    execSummaryBlock: document.getElementById('execSummaryBlock'),
    execHeadline: document.getElementById('execHeadline'),
    execContext: document.getElementById('execContext'),
    execFindingsList: document.getElementById('execFindingsList'),
    copyExecBtn: document.getElementById('copyExecBtn'),
    presentationBlock: document.getElementById('presentationBlock'),
    deckSummaryText: document.getElementById('deckSummaryText'),
    deckSlidesPreview: document.getElementById('deckSlidesPreview'),
    openSlideModalBtn: document.getElementById('openSlideModalBtn'),
    downloadPptxBtn: document.getElementById('downloadPptxBtn'),
    advisoryBlock: document.getElementById('advisoryBlock'),
    advTitleText: document.getElementById('advTitleText'),
    advSeverityBadge: document.getElementById('advSeverityBadge'),
    advOverviewText: document.getElementById('advOverviewText'),
    openAdvModalBtn: document.getElementById('openAdvModalBtn'),
    downloadPdfBtn: document.getElementById('downloadPdfBtn'),
    infographicBlock: document.getElementById('infographicBlock'),
    infoHeadlineText: document.getElementById('infoHeadlineText'),
    infoSummaryText: document.getElementById('infoSummaryText'),
    infoMetricsGrid: document.getElementById('infoMetricsGrid'),
    svgContainer: document.getElementById('svgContainer'),
    downloadSvgBtn: document.getElementById('downloadSvgBtn'),
    socialBlock: document.getElementById('socialBlock'),
    linkedinPostText: document.getElementById('linkedinPostText'),
    copyLinkedinBtn: document.getElementById('copyLinkedinBtn'),
    twitterPostText: document.getElementById('twitterPostText'),
    copyTwitterBtn: document.getElementById('copyTwitterBtn'),

    // Slide Modal
    slideViewerModal: document.getElementById('slideViewerModal'),
    slideModalTitle: document.getElementById('slideModalTitle'),
    slideCounterText: document.getElementById('slideCounterText'),
    slideCategoryChip: document.getElementById('slideCategoryChip'),
    slideTitleText: document.getElementById('slideTitleText'),
    slideBulletsList: document.getElementById('slideBulletsList'),
    slideMetricCard: document.getElementById('slideMetricCard'),
    slideMetricVal: document.getElementById('slideMetricVal'),
    slideMetricLabel: document.getElementById('slideMetricLabel'),
    speakerNotesText: document.getElementById('speakerNotesText'),
    copySpeakerNotesBtn: document.getElementById('copySpeakerNotesBtn'),
    slidePrevBtn: document.getElementById('slidePrevBtn'),
    slideNextBtn: document.getElementById('slideNextBtn'),
    slideModalDownloadBtn: document.getElementById('slideModalDownloadBtn'),
    closeSlideModalBtn: document.getElementById('closeSlideModalBtn'),

    // Advisory Modal
    advisoryViewerModal: document.getElementById('advisoryViewerModal'),
    advModalTitleText: document.getElementById('advModalTitleText'),
    advModalIdText: document.getElementById('advModalIdText'),
    advModalSeverityText: document.getElementById('advModalSeverityText'),
    advModalOverviewText: document.getElementById('advModalOverviewText'),
    advModalSystemsList: document.getElementById('advModalSystemsList'),
    advModalIocsList: document.getElementById('advModalIocsList'),
    advModalMitigationsList: document.getElementById('advModalMitigationsList'),
    advModalDownloadBtn: document.getElementById('advModalDownloadBtn'),
    closeAdvModalBtn: document.getElementById('closeAdvModalBtn'),

    // Info Modal
    infoModal: document.getElementById('infoModal'),
    closeInfoModalBtn: document.getElementById('closeInfoModalBtn'),
    confirmInfoCloseBtn: document.getElementById('confirmInfoCloseBtn'),

    // Config Drawer
    configDrawerOverlay: document.getElementById('configDrawerOverlay'),
    closeDrawerBtn: document.getElementById('closeDrawerBtn'),
    formatsList: document.getElementById('formatsList'),
    selectedFormatsCount: document.getElementById('selectedFormatsCount'),
    toggleAllFormatsBtn: document.getElementById('toggleAllFormatsBtn'),
    docTypeSelect: document.getElementById('docTypeSelect'),
    tonePillsGroup: document.getElementById('tonePillsGroup'),
    targetAudienceSelect: document.getElementById('targetAudienceSelect'),
    tierPillsGroup: document.getElementById('tierPillsGroup'),
    applyConfigBtn: document.getElementById('applyConfigBtn'),
  };

  // =========================================================
  // Initial Setup & Health Check
  // =========================================================

  function init() {
    renderConfigDrawer();
    setupEventListeners();
    checkBackendHealth();
  }

  async function checkBackendHealth() {
    try {
      const res = await fetch(`${API_BASE}/api/v1/health`);
      if (res.ok) {
        const data = await res.json();
        console.log('[CHITRA] Connected to Spring Boot Backend:', data);
      }
    } catch (e) {
      console.warn('[CHITRA] Backend connection notice:', e.message);
    }
  }

  // =========================================================
  // Event Listeners
  // =========================================================

  function setupEventListeners() {
    // Model Switching
    elements.modelOfflineBtn.addEventListener('click', () => setModelMode('offline'));
    elements.modelOnlineBtn.addEventListener('click', () => setModelMode('online'));

    // Expand / Collapse Toggle
    elements.expandToggleBtn.addEventListener('click', toggleExpandHero);

    // Intake Mode Switching
    elements.modeUploadBtn.addEventListener('click', () => setInputMode('upload'));
    elements.modePromptBtn.addEventListener('click', () => setInputMode('prompt'));

    // File Input & Drag and Drop
    elements.dropzoneEmpty.addEventListener('click', () => elements.fileInput.click());
    elements.addMoreFilesBtn.addEventListener('click', () => elements.fileInput.click());
    elements.fileInput.addEventListener('change', handleFileInput);

    ['dragenter', 'dragover'].forEach((eventName) => {
      elements.dropzoneEmpty.addEventListener(eventName, (e) => {
        e.preventDefault();
        e.stopPropagation();
        elements.dropzoneEmpty.classList.add('dragover');
      });
    });

    ['dragleave', 'drop'].forEach((eventName) => {
      elements.dropzoneEmpty.addEventListener(eventName, (e) => {
        e.preventDefault();
        e.stopPropagation();
        elements.dropzoneEmpty.classList.remove('dragover');
      });
    });

    elements.dropzoneEmpty.addEventListener('drop', (e) => {
      if (e.dataTransfer && e.dataTransfer.files && e.dataTransfer.files.length > 0) {
        addFiles(e.dataTransfer.files);
      }
    });

    // Prompt Textarea input
    elements.promptTextarea.addEventListener('input', updateProceedButtonState);

    // Proceed Button
    elements.proceedBtn.addEventListener('click', startSynthesis);

    // Pipeline Cancellation
    elements.cancelPipelineBtn.addEventListener('click', () => cancelProcessing('Synthesis cancelled by user.'));

    // Alert Dismissal
    elements.closeAlertBtn.addEventListener('click', hideError);

    // Modals
    elements.openInfoBtn.addEventListener('click', () => openModal(elements.infoModal));
    elements.closeInfoModalBtn.addEventListener('click', () => closeModal(elements.infoModal));
    elements.confirmInfoCloseBtn.addEventListener('click', () => closeModal(elements.infoModal));

    elements.closeSlideModalBtn.addEventListener('click', () => closeModal(elements.slideViewerModal));
    elements.slidePrevBtn.addEventListener('click', prevSlideModal);
    elements.slideNextBtn.addEventListener('click', nextSlideModal);
    elements.slideModalDownloadBtn.addEventListener('click', downloadCurrentPptx);

    elements.closeAdvModalBtn.addEventListener('click', () => closeModal(elements.advisoryViewerModal));
    elements.advModalDownloadBtn.addEventListener('click', downloadCurrentPdf);

    // Config Drawer
    elements.openConfigBtn.addEventListener('click', openDrawer);
    elements.closeDrawerBtn.addEventListener('click', closeDrawer);
    elements.configDrawerOverlay.addEventListener('click', (e) => {
      if (e.target === elements.configDrawerOverlay) closeDrawer();
    });
    elements.applyConfigBtn.addEventListener('click', closeDrawer);
    elements.toggleAllFormatsBtn.addEventListener('click', toggleAllFormats);

    // Drawer Inputs
    elements.docTypeSelect.addEventListener('change', (e) => {
      state.config.documentType = e.target.value;
    });

    elements.targetAudienceSelect.addEventListener('change', (e) => {
      state.config.targetAudience = e.target.value;
    });

    // Carousel Nav
    elements.carouselPrevBtn.addEventListener('click', prevCarouselItem);
    elements.carouselNextBtn.addEventListener('click', nextCarouselItem);

    // Artifact Block Quick Actions
    elements.openSlideModalBtn.addEventListener('click', () => openSlideModal(0));
    elements.downloadPptxBtn.addEventListener('click', downloadCurrentPptx);
    elements.openAdvModalBtn.addEventListener('click', openAdvisoryModal);
    elements.downloadPdfBtn.addEventListener('click', downloadCurrentPdf);
    elements.downloadSvgBtn.addEventListener('click', downloadCurrentSvg);

    // Copy Buttons
    elements.copyExecBtn.addEventListener('click', copyExecSummary);
    elements.copyLinkedinBtn.addEventListener('click', copyLinkedinPost);
    elements.copyTwitterBtn.addEventListener('click', copyTwitterPost);
    elements.copySpeakerNotesBtn.addEventListener('click', copyCurrentSpeakerNotes);

    // Keyboard support for modals and carousel
    window.addEventListener('keydown', (e) => {
      if (e.key === 'Escape') {
        closeModal(elements.slideViewerModal);
        closeModal(elements.advisoryViewerModal);
        closeModal(elements.infoModal);
        closeDrawer();
      } else if (elements.slideViewerModal.classList.contains('active')) {
        if (e.key === 'ArrowLeft') prevSlideModal();
        if (e.key === 'ArrowRight') nextSlideModal();
      }
    });
  }

  // =========================================================
  // UI State Transitions
  // =========================================================

  function setModelMode(mode) {
    if (state.isProcessing) {
      cancelProcessing('Synthesis cancelled because model mode was switched.');
    }
    state.modelMode = mode;
    elements.modelOfflineBtn.classList.toggle('active', mode === 'offline');
    elements.modelOnlineBtn.classList.toggle('active', mode === 'online');
  }

  function toggleExpandHero() {
    state.isExpanded = !state.isExpanded;
    elements.expandToggleBtn.classList.toggle('expanded', state.isExpanded);
  }

  function setInputMode(mode) {
    state.inputMode = mode;
    elements.modeUploadBtn.classList.toggle('active', mode === 'upload');
    elements.modePromptBtn.classList.toggle('active', mode === 'prompt');

    elements.uploadModeContainer.style.display = mode === 'upload' ? 'block' : 'none';
    elements.promptModeContainer.style.display = mode === 'prompt' ? 'block' : 'none';
    elements.addMoreFilesBtn.style.display = (mode === 'upload' && state.documents.length > 0) ? 'inline-flex' : 'none';

    updateProceedButtonState();
  }

  function updateProceedButtonState() {
    let canProceed = false;
    if (state.inputMode === 'prompt') {
      canProceed = elements.promptTextarea.value.trim().length > 0;
    } else {
      canProceed = state.documents.length > 0 && state.selectedDocId !== null;
    }
    elements.proceedBtn.disabled = !canProceed || state.isProcessing;
  }

  function showError(msg) {
    elements.alertMessageText.textContent = msg;
    elements.alertBanner.style.display = 'flex';
  }

  function hideError() {
    elements.alertBanner.style.display = 'none';
  }

  function openModal(modalEl) {
    modalEl.classList.add('active');
    refreshIcons();
  }

  function closeModal(modalEl) {
    modalEl.classList.remove('active');
  }

  function openDrawer() {
    elements.configDrawerOverlay.classList.add('active');
    refreshIcons();
  }

  function closeDrawer() {
    elements.configDrawerOverlay.classList.remove('active');
  }

  function refreshIcons() {
    if (window.lucide) {
      lucide.createIcons();
    }
  }

  // =========================================================
  // Files Intake & Document Grid
  // =========================================================

  function handleFileInput(e) {
    if (e.target.files && e.target.files.length > 0) {
      addFiles(e.target.files);
    }
    e.target.value = '';
  }

  function addFiles(filesList) {
    if (state.isProcessing) {
      cancelProcessing('Synthesis cancelled because new files were added.');
    }

    const newDocs = Array.from(filesList).map((file, idx) => ({
      id: `uploaded-${Date.now()}-${idx}`,
      title: file.name,
      size: `${(file.size / (1024 * 1024)).toFixed(2)} MB`,
      file: file,
    }));

    state.documents.push(...newDocs);
    if (!state.selectedDocId && state.documents.length > 0) {
      state.selectedDocId = state.documents[0].id;
    }

    renderDocumentsGrid();
    updateProceedButtonState();
    hideError();
  }

  function deleteDoc(id, e) {
    if (e) e.stopPropagation();
    if (state.isProcessing) {
      cancelProcessing('Synthesis cancelled because a document was removed.');
    }

    state.documents = state.documents.filter((d) => d.id !== id);
    if (state.selectedDocId === id) {
      state.selectedDocId = state.documents.length > 0 ? state.documents[0].id : null;
    }

    renderDocumentsGrid();
    updateProceedButtonState();
  }

  function selectDoc(id) {
    state.selectedDocId = id;
    renderDocumentsGrid();
    updateProceedButtonState();
  }

  function renderDocumentsGrid() {
    const hasDocs = state.documents.length > 0;
    elements.dropzoneEmpty.style.display = hasDocs ? 'none' : 'flex';
    elements.docsGrid.style.display = hasDocs ? 'grid' : 'none';
    elements.addMoreFilesBtn.style.display = hasDocs && state.inputMode === 'upload' ? 'inline-flex' : 'none';

    if (!hasDocs) {
      elements.docsGrid.innerHTML = '';
      return;
    }

    elements.docsGrid.innerHTML = state.documents
      .map((doc) => {
        const isSelected = state.selectedDocId === doc.id;
        return `
          <div class="doc-card ${isSelected ? 'selected' : ''}" data-id="${doc.id}">
            ${isSelected ? '<div class="doc-check-icon"><i data-lucide="check-circle-2" style="width: 20px; height: 20px;"></i></div>' : ''}
            
            <div class="paper-icon-wrap">
              <div class="paper-fold"></div>
              <div class="paper-lines">
                <div class="paper-line" style="width: 75%;"></div>
                <div class="paper-line" style="width: 50%;"></div>
                <div class="paper-line" style="width: 65%;"></div>
              </div>
              <div class="pdf-badge">PDF</div>
            </div>

            <div style="width: 100%;">
              <div class="doc-name" title="${doc.title}">${doc.title}</div>
              <div class="doc-size">${doc.size}</div>
            </div>

            <div class="doc-actions-bar">
              <button type="button" class="doc-action-btn delete" data-delete-id="${doc.id}" title="Remove file">
                <i data-lucide="trash-2" style="width: 14px; height: 14px;"></i>
              </button>
            </div>
          </div>
        `;
      })
      .join('');

    // Attach click events on rendered cards
    elements.docsGrid.querySelectorAll('.doc-card').forEach((card) => {
      card.addEventListener('click', () => selectDoc(card.dataset.id));
    });

    elements.docsGrid.querySelectorAll('[data-delete-id]').forEach((btn) => {
      btn.addEventListener('click', (e) => deleteDoc(btn.dataset.deleteId, e));
    });

    refreshIcons();
  }

  // =========================================================
  // Config Parameters Drawer Logic
  // =========================================================

  function renderConfigDrawer() {
    // Deliverables list
    elements.formatsList.innerHTML = AVAILABLE_FORMATS.map((fmt) => {
      const isChecked = state.config.deliverableFormats.includes(fmt.id);
      return `
        <div class="format-option-row ${isChecked ? 'checked' : ''}" data-format-id="${fmt.id}">
          <span>${fmt.label}</span>
          <span style="font-size: 11px;">${isChecked ? '✓' : ''}</span>
        </div>
      `;
    }).join('');

    elements.selectedFormatsCount.textContent = state.config.deliverableFormats.length;

    elements.formatsList.querySelectorAll('[data-format-id]').forEach((row) => {
      row.addEventListener('click', () => toggleFormat(row.dataset.formatId));
    });

    // Tone Pills
    elements.tonePillsGroup.querySelectorAll('[data-tone]').forEach((btn) => {
      btn.classList.toggle('checked', btn.dataset.tone === state.config.tone);
      btn.addEventListener('click', () => {
        state.config.tone = btn.dataset.tone;
        elements.tonePillsGroup.querySelectorAll('[data-tone]').forEach((b) => b.classList.toggle('checked', b === btn));
      });
    });

    // Tier Pills
    elements.tierPillsGroup.querySelectorAll('[data-tier]').forEach((btn) => {
      btn.classList.toggle('checked', btn.dataset.tier === state.config.classificationTier);
      btn.addEventListener('click', () => {
        state.config.classificationTier = btn.dataset.tier;
        elements.tierPillsGroup.querySelectorAll('[data-tier]').forEach((b) => b.classList.toggle('checked', b === btn));
      });
    });
  }

  function toggleFormat(id) {
    const list = state.config.deliverableFormats;
    if (list.includes(id)) {
      if (list.length > 1) {
        state.config.deliverableFormats = list.filter((f) => f !== id);
      }
    } else {
      state.config.deliverableFormats.push(id);
    }
    renderConfigDrawer();
  }

  function toggleAllFormats() {
    if (state.config.deliverableFormats.length === AVAILABLE_FORMATS.length) {
      state.config.deliverableFormats = ['presentation'];
      elements.toggleAllFormatsBtn.textContent = 'Select All';
    } else {
      state.config.deliverableFormats = AVAILABLE_FORMATS.map((f) => f.id);
      elements.toggleAllFormatsBtn.textContent = 'Reset';
    }
    renderConfigDrawer();
  }

  // =========================================================
  // Pipeline Synthesis Execution
  // =========================================================

  async function startSynthesis() {
    hideError();

    if (state.abortController) {
      state.abortController.abort();
    }
    state.abortController = new AbortController();

    state.isProcessing = true;
    state.resultsData = null;
    state.progressVal = 0;
    state.startTime = Date.now();

    updateProceedButtonState();

    // Show Pipeline Tracker
    elements.pipelineTrackerSection.style.display = 'block';
    elements.cancelPipelineBtn.style.display = 'inline-flex';
    elements.completeBadge.style.display = 'none';
    elements.trackerStageTitle.textContent = 'Executing Synthesis';
    elements.trackerStageSub.textContent = 'Analyzing document context and synthesizing assets...';
    elements.carouselSection.style.display = 'none';
    elements.artifactSection.style.display = 'none';

    // Start progress simulation ticker
    clearInterval(state.progressTimer);
    state.progressTimer = setInterval(() => {
      if (state.progressVal < 92) {
        state.progressVal = Math.min(95, state.progressVal + Math.random() * 8 + 3);
        updateProgressUI(state.progressVal);
      }
    }, 350);

    // Prepare FormData
    const formData = new FormData();
    if (state.inputMode === 'upload') {
      const selectedDoc = state.documents.find((d) => d.id === state.selectedDocId);
      if (selectedDoc && selectedDoc.file) {
        formData.append('file', selectedDoc.file);
      }
    } else {
      const text = elements.promptTextarea.value.trim();
      if (text) {
        formData.append('prompt_text', text);
      }
    }

    formData.append('model_mode', state.modelMode);
    formData.append('document_type', state.config.documentType);
    formData.append('tone', state.config.tone);
    formData.append('target_audience', state.config.targetAudience);
    formData.append('classification_tier', state.config.classificationTier);
    formData.append('deliverable_formats', state.config.deliverableFormats.join(','));

    try {
      const res = await fetch(`${API_BASE}/api/v1/transform`, {
        method: 'POST',
        body: formData,
        signal: state.abortController.signal,
      });

      clearInterval(state.progressTimer);

      if (!res.ok) {
        let errDetail = 'Backend synthesis failed.';
        try {
          const errJson = await res.json();
          if (errJson?.detail) errDetail = errJson.detail;
          else if (errJson?.message) errDetail = errJson.message;
        } catch (_) {}
        throw new Error(errDetail);
      }

      const responseData = await res.json();
      finishSynthesis(responseData);

    } catch (err) {
      clearInterval(state.progressTimer);
      if (err.name === 'AbortError') {
        console.log('[CHITRA] Synthesis cancelled.');
        elements.pipelineTrackerSection.style.display = 'none';
        state.isProcessing = false;
        updateProceedButtonState();
        return;
      }

      console.error('[CHITRA] Error during synthesis:', err);
      state.isProcessing = false;
      elements.pipelineTrackerSection.style.display = 'none';
      updateProceedButtonState();
      showError(err.message || 'Connection failed to backend at http://localhost:8000.');
    }
  }

  function cancelProcessing(reason) {
    if (state.abortController) {
      state.abortController.abort();
      state.abortController = null;
    }
    clearInterval(state.progressTimer);
    state.isProcessing = false;
    state.progressVal = 0;
    elements.pipelineTrackerSection.style.display = 'none';
    updateProceedButtonState();
    if (reason) {
      showError(reason);
    }
  }

  function updateProgressUI(val) {
    const rounded = Math.round(val);
    elements.progressPercentText.textContent = `${rounded}%`;
    elements.progressBarFill.style.width = `${rounded}%`;
  }

  function finishSynthesis(data) {
    state.isProcessing = false;
    state.resultsData = data;
    updateProceedButtonState();

    // 100% progress
    updateProgressUI(100);
    const elapsed = state.startTime ? ((Date.now() - state.startTime) / 1000).toFixed(1) : (data.processing_time_seconds || '1.8');
    elements.trackerStageTitle.textContent = 'Processing Complete';
    elements.trackerStageSub.textContent = 'Deliverables generated successfully.';
    elements.cancelPipelineBtn.style.display = 'none';
    elements.completeBadge.style.display = 'inline-flex';
    elements.completeTimeText.textContent = `Completed in ${elapsed}s`;

    // Build and render carousel
    buildCarouselItems(data);
    renderCarousel();

    // Render detailed artifact blocks
    renderArtifactResults(data);

    // Smooth scroll to carousel
    setTimeout(() => {
      elements.carouselSection.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }, 250);

    refreshIcons();
  }

  // =========================================================
  // Carousel Engine
  // =========================================================

  function buildCarouselItems(data) {
    const list = [];
    let counter = 1;

    // 1. Executive Summary
    if (data.executive_summary) {
      list.push({
        heading: `${counter++} - Summary`,
        badge: 'Executive Briefing',
        title: data.executive_summary.title || data.executive_summary.headline || 'Executive Intelligence Summary',
        desc: data.executive_summary.strategic_context || 'High-level strategic takeaway, operational impact, and recommendations.',
        actionText: 'View Full Summary',
        onAction: () => elements.artifactSection.scrollIntoView({ behavior: 'smooth' }),
      });
    }

    // 2. Presentation Deck
    if (data.deck_structure || data.pptx_download_url) {
      const slideCount = data.deck_structure?.slides?.length || data.slide_count || 3;
      list.push({
        heading: `${counter++} - Presentation`,
        badge: `${slideCount} Slides Deck`,
        title: data.deck_structure?.deck_title || data.title || 'Executive Slide Deck',
        desc: `${slideCount} Slides interactive briefing presentation ready for leadership review.`,
        actionText: 'Preview Slide Deck',
        onAction: () => openSlideModal(0),
      });
    }

    // 3. PDF Advisory
    if (data.advisory_structure || data.pdf_download_url) {
      list.push({
        heading: `${counter++} - PDF Advisory`,
        badge: 'Official Document',
        title: data.advisory_structure?.title || 'Formal Policy Advisory PDF',
        desc: data.advisory_structure?.threat_overview || 'Compliance-ready official advisory document formatted with executive mandate and seal.',
        actionText: 'Preview PDF Advisory',
        onAction: openAdvisoryModal,
      });
    }

    // 4. Infographic
    if (data.infographic) {
      list.push({
        heading: `${counter++} - Visual / Image`,
        badge: 'Infographic HD',
        title: data.infographic.headline || 'Visual Threat Diagram & Infographic',
        desc: data.infographic.summary || 'Vector graphics, metrics, and visual infographic layout.',
        actionText: 'Explore Infographic Asset',
        onAction: () => elements.artifactSection.scrollIntoView({ behavior: 'smooth' }),
      });
    }

    // 5. Social Posts
    if (data.social_posts?.linkedin || data.social_posts?.twitter) {
      list.push({
        heading: `${counter++} - Social Media Campaign`,
        badge: 'Social Media Pack',
        title: 'Multi-Channel Social Broadcasts',
        desc: 'LinkedIn executive post & Twitter/X thread ready for multi-channel distribution.',
        actionText: 'View Social Broadcasts',
        onAction: () => elements.artifactSection.scrollIntoView({ behavior: 'smooth' }),
      });
    }

    state.carouselItems = list;
    state.carouselIndex = 0;
  }

  function renderCarousel() {
    if (state.carouselItems.length === 0) {
      elements.carouselSection.style.display = 'none';
      return;
    }

    elements.carouselSection.style.display = 'block';
    elements.deliverablesCountBadge.textContent = `${state.carouselItems.length} Deliverables Ready`;

    const item = state.carouselItems[state.carouselIndex];
    elements.carouselHeadingBadge.textContent = item.heading;
    elements.carouselTypeBadge.textContent = item.badge;
    elements.carouselIndexCounter.textContent = `${state.carouselIndex + 1} / ${state.carouselItems.length}`;
    elements.carouselItemTitle.textContent = item.title;
    elements.carouselItemDesc.textContent = item.desc;
    elements.carouselActionBtn.querySelector('span').textContent = item.actionText;
    elements.carouselActionBtn.onclick = item.onAction;

    // Render Dots
    elements.carouselDots.innerHTML = state.carouselItems
      .map((_, idx) => `<button type="button" class="carousel-dot ${idx === state.carouselIndex ? 'active' : ''}" data-dot-idx="${idx}"></button>`)
      .join('');

    elements.carouselDots.querySelectorAll('[data-dot-idx]').forEach((dot) => {
      dot.addEventListener('click', () => {
        state.carouselIndex = parseInt(dot.dataset.dotIdx, 10);
        renderCarousel();
      });
    });

    refreshIcons();
  }

  function prevCarouselItem() {
    if (state.carouselItems.length === 0) return;
    state.carouselIndex = (state.carouselIndex > 0) ? state.carouselIndex - 1 : state.carouselItems.length - 1;
    renderCarousel();
  }

  function nextCarouselItem() {
    if (state.carouselItems.length === 0) return;
    state.carouselIndex = (state.carouselIndex < state.carouselItems.length - 1) ? state.carouselIndex + 1 : 0;
    renderCarousel();
  }

  // =========================================================
  // Detailed Artifact Results
  // =========================================================

  function renderArtifactResults(data) {
    elements.artifactSection.style.display = 'block';
    elements.artifactMainTitle.textContent = data.title || 'Executive Deliverable Report';
    elements.artifactModelBadge.textContent = data.model_mode === 'online' ? `Online: ${data.model_used}` : `Offline: ${data.model_used}`;
    elements.artifactTierBadge.textContent = data.classification_tier || 'PUBLIC';

    // 1. Executive Summary
    if (data.executive_summary) {
      elements.execSummaryBlock.style.display = 'block';
      elements.execHeadline.textContent = data.executive_summary.headline || 'Strategic Assessment';
      elements.execContext.textContent = data.executive_summary.strategic_context || '';
      elements.execFindingsList.innerHTML = (data.executive_summary.key_findings || [])
        .map((f) => `<li>${f}</li>`)
        .join('');
    } else {
      elements.execSummaryBlock.style.display = 'none';
    }

    // 2. Presentation Deck Block
    if (data.deck_structure || data.pptx_download_url) {
      elements.presentationBlock.style.display = 'block';
      elements.deckSummaryText.textContent = data.deck_structure?.summary_takeaway || 'Structured presentation deck with executive takeaways and speaker notes.';
      const slides = data.deck_structure?.slides || [];
      elements.deckSlidesPreview.innerHTML = slides.map((s, idx) => `
        <div style="background: #FFFFFF; border: 1px solid #E2E8F0; border-radius: 8px; padding: 10px 14px; display: flex; justify-content: space-between; align-items: center;">
          <span style="font-weight: 700; font-size: 0.85rem; color: #1E293B;">Slide ${idx + 1}: ${s.title}</span>
          <button type="button" class="secondary-pill-btn" style="padding: 4px 10px; font-size: 0.7rem;" onclick="window.CHITRA_openSlide(${idx})">View</button>
        </div>
      `).join('');
    } else {
      elements.presentationBlock.style.display = 'none';
    }

    // 3. Security Advisory Block
    if (data.advisory_structure || data.pdf_download_url) {
      elements.advisoryBlock.style.display = 'block';
      elements.advTitleText.textContent = data.advisory_structure?.title || 'Security Directive';
      elements.advSeverityBadge.textContent = (data.advisory_structure?.severity || 'HIGH').toUpperCase();
      elements.advOverviewText.textContent = data.advisory_structure?.threat_overview || '';
    } else {
      elements.advisoryBlock.style.display = 'none';
    }

    // 4. Infographic Block
    if (data.infographic) {
      elements.infographicBlock.style.display = 'block';
      elements.infoHeadlineText.textContent = data.infographic.headline || 'Threat Telemetry Dashboard';
      elements.infoSummaryText.textContent = data.infographic.summary || '';
      
      const metrics = data.infographic.metrics || [];
      elements.infoMetricsGrid.innerHTML = metrics.map((m) => `
        <div class="metric-quad-card">
          <div class="metric-quad-value">${m.value}</div>
          <div class="metric-quad-label">${m.label}</div>
        </div>
      `).join('');

      if (data.infographic.svg_code) {
        elements.svgContainer.innerHTML = data.infographic.svg_code;
      }
    } else {
      elements.infographicBlock.style.display = 'none';
    }

    // 5. Social Posts Block
    if (data.social_posts) {
      elements.socialBlock.style.display = 'block';
      elements.linkedinPostText.textContent = data.social_posts.linkedin || 'No LinkedIn post generated.';
      elements.twitterPostText.textContent = data.social_posts.twitter || 'No Twitter thread generated.';
    } else {
      elements.socialBlock.style.display = 'none';
    }

    refreshIcons();
  }

  // =========================================================
  // Modals Implementation
  // =========================================================

  window.CHITRA_openSlide = function (index) {
    openSlideModal(index);
  };

  function openSlideModal(index) {
    if (!state.resultsData?.deck_structure) return;
    state.slideModalIndex = index || 0;
    renderSlideModalContent();
    openModal(elements.slideViewerModal);
  }

  function renderSlideModalContent() {
    const deck = state.resultsData?.deck_structure;
    if (!deck) return;

    const slides = deck.slides || [];
    if (state.slideModalIndex >= slides.length) state.slideModalIndex = 0;
    if (state.slideModalIndex < 0) state.slideModalIndex = slides.length - 1;

    const currentSlide = slides[state.slideModalIndex];
    elements.slideModalTitle.textContent = deck.deck_title || 'Presentation Deck';
    elements.slideCounterText.textContent = `Slide ${state.slideModalIndex + 1} of ${slides.length}`;

    elements.slideCategoryChip.textContent = currentSlide?.header || 'CATEGORY';
    elements.slideTitleText.textContent = currentSlide?.title || 'Overview';

    elements.slideBulletsList.innerHTML = (currentSlide?.bullet_points || [])
      .map((b) => `<li>${b}</li>`)
      .join('');

    const hasMetric = currentSlide?.key_metric;
    elements.slideMetricCard.style.display = hasMetric ? 'flex' : 'none';
    if (hasMetric) {
      elements.slideMetricVal.textContent = currentSlide.key_metric;
      elements.slideMetricLabel.textContent = currentSlide.metric_label || 'Key Indicator';
    }

    elements.speakerNotesText.textContent = currentSlide?.speaker_notes || 'No narration available for this slide.';
  }

  function prevSlideModal() {
    state.slideModalIndex--;
    renderSlideModalContent();
  }

  function nextSlideModal() {
    state.slideModalIndex++;
    renderSlideModalContent();
  }

  function openAdvisoryModal() {
    const adv = state.resultsData?.advisory_structure;
    if (!adv) return;

    elements.advModalTitleText.textContent = adv.title || 'Security Advisory';
    elements.advModalIdText.textContent = adv.advisory_id || 'CHITRA-ADV-2026-01';
    elements.advModalSeverityText.textContent = (adv.severity || 'HIGH').toUpperCase();
    elements.advModalOverviewText.textContent = adv.threat_overview || 'No overview available.';

    elements.advModalSystemsList.innerHTML = (adv.affected_systems || [])
      .map((s) => `<li>${s}</li>`)
      .join('');

    elements.advModalIocsList.innerHTML = (adv.indicators_of_compromise || [])
      .map((i) => `<li>${i}</li>`)
      .join('');

    elements.advModalMitigationsList.innerHTML = (adv.mitigation_steps || [])
      .map((m, idx) => `<li><strong>[${idx + 1}]</strong> ${m}</li>`)
      .join('');

    openModal(elements.advisoryViewerModal);
  }

  // =========================================================
  // Download Helpers
  // =========================================================

  function downloadCurrentPptx() {
    const url = state.resultsData?.pptx_download_url;
    if (!url) return;
    const downloadLink = url.startsWith('http') ? url : `${API_BASE}${url}`;
    triggerFileDownload(downloadLink, `Deck_${state.resultsData?.title || 'CHITRA'}.pptx`);
  }

  function downloadCurrentPdf() {
    const url = state.resultsData?.pdf_download_url;
    if (!url) return;
    const downloadLink = url.startsWith('http') ? url : `${API_BASE}${url}`;
    triggerFileDownload(downloadLink, `Advisory_${state.resultsData?.title || 'CHITRA'}.pdf`);
  }

  function downloadCurrentSvg() {
    const svgCode = state.resultsData?.infographic?.svg_code;
    if (!svgCode) return;
    const blob = new Blob([svgCode], { type: 'image/svg+xml;charset=utf-8' });
    const blobUrl = URL.createObjectURL(blob);
    triggerFileDownload(blobUrl, `Threat_Infographic_${Date.now()}.svg`);
    setTimeout(() => URL.revokeObjectURL(blobUrl), 1000);
  }

  function triggerFileDownload(url, filename) {
    const a = document.createElement('a');
    a.href = url;
    a.download = filename || 'download';
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
  }

  // =========================================================
  // Clipboard Copy Helpers
  // =========================================================

  function copyExecSummary() {
    const exec = state.resultsData?.executive_summary;
    if (!exec) return;
    const text = `${exec.headline}\n\n${exec.strategic_context}\n\nKey Findings:\n${(exec.key_findings || []).map((f) => `• ${f}`).join('\n')}\n\nRecommendations:\n${(exec.recommendations || []).map((r) => `• ${r}`).join('\n')}`;
    copyToClipboard(text, elements.copyExecBtn);
  }

  function copyLinkedinPost() {
    const text = state.resultsData?.social_posts?.linkedin || '';
    copyToClipboard(text, elements.copyLinkedinBtn);
  }

  function copyTwitterPost() {
    const text = state.resultsData?.social_posts?.twitter || '';
    copyToClipboard(text, elements.copyTwitterBtn);
  }

  function copyCurrentSpeakerNotes() {
    const text = elements.speakerNotesText.textContent || '';
    copyToClipboard(text, elements.copySpeakerNotesBtn);
  }

  function copyToClipboard(text, btnEl) {
    if (!navigator.clipboard) return;
    navigator.clipboard.writeText(text).then(() => {
      btnEl.classList.add('copied');
      const originalHtml = btnEl.innerHTML;
      btnEl.innerHTML = '<span>Copied!</span>';
      setTimeout(() => {
        btnEl.classList.remove('copied');
        btnEl.innerHTML = originalHtml;
        refreshIcons();
      }, 1800);
    });
  }

  // Initialize on load
  document.addEventListener('DOMContentLoaded', init);

})();
