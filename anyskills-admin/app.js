// 后端地址：默认本地开发地址；部署时可在 index.html 加载 app.js 前设置 window.API_BASE 覆盖
const API_BASE = window.API_BASE || 'http://localhost:8080';
const TOKEN_KEY = 'anyskills_admin_token';

const state = {
  view: 'withdraw',
  page: 1,
  size: 10,
  total: 0,
  authPage: 1,
  authSize: 10,
  authTotal: 0,
  reportPage: 1,
  reportSize: 10,
  reportTotal: 0,
  userPage: 1,
  userSize: 10,
  userTotal: 0,
  demandPage: 1,
  demandSize: 10,
  demandTotal: 0,
  orderPage: 1,
  orderSize: 10,
  orderTotal: 0,
  servicePage: 1,
  serviceSize: 10,
  serviceTotal: 0,
  momentPage: 1,
  momentSize: 10,
  momentTotal: 0,
  evalPage: 1,
  evalSize: 10,
  evalTotal: 0,
  operationLogPage: 1,
  operationLogSize: 10,
  operationLogTotal: 0,
  refundPage: 1,
  refundSize: 10,
  refundTotal: 0,
  announcementPage: 1,
  announcementSize: 10,
  announcementTotal: 0,
  riskPage: 1,
  riskSize: 10,
  riskTotal: 0,
  memberPage: 1,
  memberSize: 10,
  memberTotal: 0,
  role: null,
  adminName: null,
  token: sessionStorage.getItem(TOKEN_KEY) || ''
};

const loginView = document.querySelector('#loginView');
const adminView = document.querySelector('#adminView');
const loginForm = document.querySelector('#loginForm');
const loginError = document.querySelector('#loginError');
const username = document.querySelector('#username');
const password = document.querySelector('#password');
const statusFilter = document.querySelector('#statusFilter');
const accountTypeFilter = document.querySelector('#accountTypeFilter');
const userIdFilter = document.querySelector('#userIdFilter');
const withdrawRows = document.querySelector('#withdrawRows');
const emptyState = document.querySelector('#emptyState');
const totalCount = document.querySelector('#totalCount');
const pageInfo = document.querySelector('#pageInfo');
const refreshBtn = document.querySelector('#refreshBtn');
const exportWithdrawBtn = document.querySelector('#exportWithdrawBtn');
const logoutBtn = document.querySelector('#logoutBtn');
const prevPageBtn = document.querySelector('#prevPageBtn');
const nextPageBtn = document.querySelector('#nextPageBtn');
const navItems = document.querySelectorAll('.nav-item[data-view]');
const withdrawPanel = document.querySelector('#withdrawPanel');
const authPanel = document.querySelector('#authPanel');
const reportPanel = document.querySelector('#reportPanel');
const userPanel = document.querySelector('#userPanel');
const demandPanel = document.querySelector('#demandPanel');
const orderPanel = document.querySelector('#orderPanel');
const servicePanel = document.querySelector('#servicePanel');
const momentPanel = document.querySelector('#momentPanel');
const evaluationPanel = document.querySelector('#evaluationPanel');
const categoryPanel = document.querySelector('#categoryPanel');
const bannerPanel = document.querySelector('#bannerPanel');
const statsPanel = document.querySelector('#statsPanel');
const operationLogPanel = document.querySelector('#operationLogPanel');
const refundPanel = document.querySelector('#refundPanel');
const addRefundBtn = document.querySelector('#addRefundBtn');
const refreshRefundsBtn = document.querySelector('#refreshRefundsBtn');
const refundFormWrap = document.querySelector('#refundFormWrap');
const refundForm = document.querySelector('#refundForm');
const refundOrderId = document.querySelector('#refundOrderId');
const refundReason = document.querySelector('#refundReason');
const cancelRefundBtn = document.querySelector('#cancelRefundBtn');
const refundStatusFilter = document.querySelector('#refundStatusFilter');
const refundOrderNoFilter = document.querySelector('#refundOrderNoFilter');
const refundUserIdFilter = document.querySelector('#refundUserIdFilter');
const refundKeywordFilter = document.querySelector('#refundKeywordFilter');
const refundTotalCount = document.querySelector('#refundTotalCount');
const refundPageInfo = document.querySelector('#refundPageInfo');
const refundRows = document.querySelector('#refundRows');
const refundEmptyState = document.querySelector('#refundEmptyState');
const prevRefundPageBtn = document.querySelector('#prevRefundPageBtn');
const nextRefundPageBtn = document.querySelector('#nextRefundPageBtn');
const announcementPanel = document.querySelector('#announcementPanel');
const addAnnouncementBtn = document.querySelector('#addAnnouncementBtn');
const refreshAnnouncementsBtn = document.querySelector('#refreshAnnouncementsBtn');
const announcementFormWrap = document.querySelector('#announcementFormWrap');
const announcementForm = document.querySelector('#announcementForm');
const announcementFormTitle = document.querySelector('#announcementFormTitle');
const announcementId = document.querySelector('#announcementId');
const announcementTitle = document.querySelector('#announcementTitle');
const announcementCategory = document.querySelector('#announcementCategory');
const announcementTarget = document.querySelector('#announcementTarget');
const announcementLink = document.querySelector('#announcementLink');
const announcementContent = document.querySelector('#announcementContent');
const announcementPublishBtn = document.querySelector('#announcementPublishBtn');
const cancelAnnouncementBtn = document.querySelector('#cancelAnnouncementBtn');
const announcementStatusFilter = document.querySelector('#announcementStatusFilter');
const announcementKeywordFilter = document.querySelector('#announcementKeywordFilter');
const announcementTotalCount = document.querySelector('#announcementTotalCount');
const announcementPageInfo = document.querySelector('#announcementPageInfo');
const announcementRows = document.querySelector('#announcementRows');
const announcementEmptyState = document.querySelector('#announcementEmptyState');
const prevAnnouncementPageBtn = document.querySelector('#prevAnnouncementPageBtn');
const nextAnnouncementPageBtn = document.querySelector('#nextAnnouncementPageBtn');
const riskPanel = document.querySelector('#riskPanel');
const memberPanel = document.querySelector('#memberPanel');
const memberLevelFilter = document.querySelector('#memberLevelFilter');
const memberKeywordFilter = document.querySelector('#memberKeywordFilter');
const memberTotalCount = document.querySelector('#memberTotalCount');
const memberPageInfo = document.querySelector('#memberPageInfo');
const memberRows = document.querySelector('#memberRows');
const memberEmptyState = document.querySelector('#memberEmptyState');
const prevMemberPageBtn = document.querySelector('#prevMemberPageBtn');
const nextMemberPageBtn = document.querySelector('#nextMemberPageBtn');
const refreshMembersBtn = document.querySelector('#refreshMembersBtn');
const memberLevelModal = document.querySelector('#memberLevelModal');
const memberLevelForm = document.querySelector('#memberLevelForm');
const memberLevelUserId = document.querySelector('#memberLevelUserId');
const memberLevelSelect = document.querySelector('#memberLevelSelect');
const memberLevelMonths = document.querySelector('#memberLevelMonths');
const memberLevelReason = document.querySelector('#memberLevelReason');
const memberRightsModal = document.querySelector('#memberRightsModal');
const memberRightsForm = document.querySelector('#memberRightsForm');
const memberRightsUserId = document.querySelector('#memberRightsUserId');
const memberRightsBrowse = document.querySelector('#memberRightsBrowse');
const memberRightsUnlock = document.querySelector('#memberRightsUnlock');
const memberRightsGeneral = document.querySelector('#memberRightsGeneral');
const memberRightsTop = document.querySelector('#memberRightsTop');
const memberRightsReason = document.querySelector('#memberRightsReason');
const scanRiskBtn = document.querySelector('#scanRiskBtn');
const refreshRiskBtn = document.querySelector('#refreshRiskBtn');
const riskStatusFilter = document.querySelector('#riskStatusFilter');
const riskRuleFilter = document.querySelector('#riskRuleFilter');
const riskLevelFilter = document.querySelector('#riskLevelFilter');
const riskKeywordFilter = document.querySelector('#riskKeywordFilter');
const riskTotalCount = document.querySelector('#riskTotalCount');
const riskPageInfo = document.querySelector('#riskPageInfo');
const riskRows = document.querySelector('#riskRows');
const riskEmptyState = document.querySelector('#riskEmptyState');
const prevRiskPageBtn = document.querySelector('#prevRiskPageBtn');
const nextRiskPageBtn = document.querySelector('#nextRiskPageBtn');
const authStatusFilter = document.querySelector('#authStatusFilter');
const authTypeFilter = document.querySelector('#authTypeFilter');
const authUserIdFilter = document.querySelector('#authUserIdFilter');
const authRows = document.querySelector('#authRows');
const authEmptyState = document.querySelector('#authEmptyState');
const authTotalCount = document.querySelector('#authTotalCount');
const authPageInfo = document.querySelector('#authPageInfo');
const refreshAuthBtn = document.querySelector('#refreshAuthBtn');
const exportAuthBtn = document.querySelector('#exportAuthBtn');
const prevAuthPageBtn = document.querySelector('#prevAuthPageBtn');
const nextAuthPageBtn = document.querySelector('#nextAuthPageBtn');
const reportStatusFilter = document.querySelector('#reportStatusFilter');
const reportUserIdFilter = document.querySelector('#reportUserIdFilter');
const reportRows = document.querySelector('#reportRows');
const reportEmptyState = document.querySelector('#reportEmptyState');
const reportTotalCount = document.querySelector('#reportTotalCount');
const reportPageInfo = document.querySelector('#reportPageInfo');
const refreshReportsBtn = document.querySelector('#refreshReportsBtn');
const exportReportBtn = document.querySelector('#exportReportBtn');
const prevReportPageBtn = document.querySelector('#prevReportPageBtn');
const nextReportPageBtn = document.querySelector('#nextReportPageBtn');
const userStatusFilter = document.querySelector('#userStatusFilter');
const userKeywordFilter = document.querySelector('#userKeywordFilter');
const userRows = document.querySelector('#userRows');
const userEmptyState = document.querySelector('#userEmptyState');
const userTotalCount = document.querySelector('#userTotalCount');
const userPageInfo = document.querySelector('#userPageInfo');
const refreshUsersBtn = document.querySelector('#refreshUsersBtn');
const exportUserBtn = document.querySelector('#exportUserBtn');
const prevUserPageBtn = document.querySelector('#prevUserPageBtn');
const nextUserPageBtn = document.querySelector('#nextUserPageBtn');
const demandStatusFilter = document.querySelector('#demandStatusFilter');
const demandUserIdFilter = document.querySelector('#demandUserIdFilter');
const demandKeywordFilter = document.querySelector('#demandKeywordFilter');
const demandRows = document.querySelector('#demandRows');
const demandEmptyState = document.querySelector('#demandEmptyState');
const demandTotalCount = document.querySelector('#demandTotalCount');
const demandPageInfo = document.querySelector('#demandPageInfo');
const refreshDemandsBtn = document.querySelector('#refreshDemandsBtn');
const exportDemandBtn = document.querySelector('#exportDemandBtn');
const prevDemandPageBtn = document.querySelector('#prevDemandPageBtn');
const nextDemandPageBtn = document.querySelector('#nextDemandPageBtn');
const orderStatusFilter = document.querySelector('#orderStatusFilter');
const orderTypeFilter = document.querySelector('#orderTypeFilter');
const orderUserIdFilter = document.querySelector('#orderUserIdFilter');
const orderKeywordFilter = document.querySelector('#orderKeywordFilter');
const orderRows = document.querySelector('#orderRows');
const orderEmptyState = document.querySelector('#orderEmptyState');
const orderTotalCount = document.querySelector('#orderTotalCount');
const orderPageInfo = document.querySelector('#orderPageInfo');
const refreshOrdersBtn = document.querySelector('#refreshOrdersBtn');
const exportOrderBtn = document.querySelector('#exportOrderBtn');
const prevOrderPageBtn = document.querySelector('#prevOrderPageBtn');
const nextOrderPageBtn = document.querySelector('#nextOrderPageBtn');
const serviceStatusFilter = document.querySelector('#serviceStatusFilter');
const serviceUserIdFilter = document.querySelector('#serviceUserIdFilter');
const serviceKeywordFilter = document.querySelector('#serviceKeywordFilter');
const serviceRows = document.querySelector('#serviceRows');
const serviceEmptyState = document.querySelector('#serviceEmptyState');
const serviceTotalCount = document.querySelector('#serviceTotalCount');
const servicePageInfo = document.querySelector('#servicePageInfo');
const refreshServicesBtn = document.querySelector('#refreshServicesBtn');
const exportServiceBtn = document.querySelector('#exportServiceBtn');
const prevServicePageBtn = document.querySelector('#prevServicePageBtn');
const nextServicePageBtn = document.querySelector('#nextServicePageBtn');
const momentStatusFilter = document.querySelector('#momentStatusFilter');
const momentUserIdFilter = document.querySelector('#momentUserIdFilter');
const momentKeywordFilter = document.querySelector('#momentKeywordFilter');
const momentRows = document.querySelector('#momentRows');
const momentEmptyState = document.querySelector('#momentEmptyState');
const momentTotalCount = document.querySelector('#momentTotalCount');
const momentPageInfo = document.querySelector('#momentPageInfo');
const refreshMomentsBtn = document.querySelector('#refreshMomentsBtn');
const exportMomentBtn = document.querySelector('#exportMomentBtn');
const prevMomentPageBtn = document.querySelector('#prevMomentPageBtn');
const nextMomentPageBtn = document.querySelector('#nextMomentPageBtn');
const evalOrderIdFilter = document.querySelector('#evalOrderIdFilter');
const evalUserIdFilter = document.querySelector('#evalUserIdFilter');
const evalRows = document.querySelector('#evalRows');
const evalEmptyState = document.querySelector('#evalEmptyState');
const evalTotalCount = document.querySelector('#evalTotalCount');
const evalPageInfo = document.querySelector('#evalPageInfo');
const refreshEvaluationsBtn = document.querySelector('#refreshEvaluationsBtn');
const exportEvaluationBtn = document.querySelector('#exportEvaluationBtn');
const prevEvalPageBtn = document.querySelector('#prevEvalPageBtn');
const nextEvalPageBtn = document.querySelector('#nextEvalPageBtn');
const categoryTypeFilter = document.querySelector('#categoryTypeFilter');
const categoryRows = document.querySelector('#categoryRows');
const categoryEmptyState = document.querySelector('#categoryEmptyState');
const refreshCategoriesBtn = document.querySelector('#refreshCategoriesBtn');
const exportCategoryBtn = document.querySelector('#exportCategoryBtn');
const categoryForm = document.querySelector('#categoryForm');
const categoryIdInput = document.querySelector('#categoryId');
const categoryNameInput = document.querySelector('#categoryName');
const categoryTypeInput = document.querySelector('#categoryType');
const categorySortInput = document.querySelector('#categorySort');
const categoryStatusInput = document.querySelector('#categoryStatus');
const categoryFormTitle = document.querySelector('#categoryFormTitle');
const cancelCategoryBtn = document.querySelector('#cancelCategoryBtn');
const bannerRows = document.querySelector('#bannerRows');
const bannerEmptyState = document.querySelector('#bannerEmptyState');
const refreshBannersBtn = document.querySelector('#refreshBannersBtn');
const bannerForm = document.querySelector('#bannerForm');
const bannerIdInput = document.querySelector('#bannerId');
const bannerTitleInput = document.querySelector('#bannerTitle');
const bannerImageUrlInput = document.querySelector('#bannerImageUrl');
const bannerLinkUrlInput = document.querySelector('#bannerLinkUrl');
const bannerSortInput = document.querySelector('#bannerSort');
const bannerStatusInput = document.querySelector('#bannerStatus');
const bannerFormTitle = document.querySelector('#bannerFormTitle');
const cancelBannerBtn = document.querySelector('#cancelBannerBtn');
const changePasswordBtn = document.querySelector('#changePasswordBtn');
const passwordModal = document.querySelector('#passwordModal');
const passwordForm = document.querySelector('#passwordForm');
const oldPasswordInput = document.querySelector('#oldPassword');
const newPasswordInput = document.querySelector('#newPassword');
const confirmPasswordInput = document.querySelector('#confirmPassword');
const detailModal = document.querySelector('#detailModal');
const detailModalTitle = document.querySelector('#detailModalTitle');
const detailModalBody = document.querySelector('#detailModalBody');
const walletModal = document.querySelector('#walletModal');
const walletModalTitle = document.querySelector('#walletModalTitle');
const walletBalanceEl = document.querySelector('#walletBalance');
const walletFlowRows = document.querySelector('#walletFlowRows');
const walletFlowEmpty = document.querySelector('#walletFlowEmpty');
const walletPageInfo = document.querySelector('#walletPageInfo');
const walletPrevBtn = document.querySelector('#walletPrevBtn');
const walletNextBtn = document.querySelector('#walletNextBtn');
const walletState = { userId: null, page: 1, size: 10, total: 0 };
const trendDaysSelect = document.querySelector('#trendDaysSelect');
const reportTargetTypeFilter = document.querySelector('#reportTargetTypeFilter');
const reportTypeFilter = document.querySelector('#reportTypeFilter');
const statsCards = document.querySelector('#statsCards');
const trendRows = document.querySelector('#trendRows');
const refreshStatsBtn = document.querySelector('#refreshStatsBtn');
const exportTrendBtn = document.querySelector('#exportTrendBtn');
const operationLogModuleFilter = document.querySelector('#operationLogModuleFilter');
const operationLogActionFilter = document.querySelector('#operationLogActionFilter');
const operationLogAdminFilter = document.querySelector('#operationLogAdminFilter');
const operationLogRows = document.querySelector('#operationLogRows');
const operationLogEmptyState = document.querySelector('#operationLogEmptyState');
const operationLogTotalCount = document.querySelector('#operationLogTotalCount');
const operationLogPageInfo = document.querySelector('#operationLogPageInfo');
const refreshOperationLogsBtn = document.querySelector('#refreshOperationLogsBtn');
const exportOperationLogBtn = document.querySelector('#exportOperationLogBtn');
const prevOperationLogPageBtn = document.querySelector('#prevOperationLogPageBtn');
const nextOperationLogPageBtn = document.querySelector('#nextOperationLogPageBtn');
const managersPanel = document.querySelector('#managersPanel');
const managerRows = document.querySelector('#managerRows');
const managerEmptyState = document.querySelector('#managerEmptyState');
const managerFormWrap = document.querySelector('#managerFormWrap');
const managerForm = document.querySelector('#managerForm');
const managerUsername = document.querySelector('#managerUsername');
const managerPassword = document.querySelector('#managerPassword');
const managerRole = document.querySelector('#managerRole');
const cancelManagerBtn = document.querySelector('#cancelManagerBtn');
const addManagerBtn = document.querySelector('#addManagerBtn');
const adminNameEl = document.querySelector('#adminNameEl');
const adminRoleEl = document.querySelector('#adminRoleEl');

const statusText = {
  0: '待审',
  1: '已通过',
  2: '已完成',
  3: '已驳回'
};

const accountText = {
  1: '现金',
  2: '积分'
};

const userStatusText = {
  0: '封禁',
  1: '正常'
};

const authStatusText = {
  0: '待审',
  1: '已通过',
  2: '已驳回'
};

const authTypeText = {
  1: '实名认证',
  2: '车产认证',
  3: '房产认证',
  4: '达人认证'
};

const reportStatusText = {
  0: '待处理',
  1: '成立',
  2: '不成立'
};

const reportTypeText = {
  1: '联系方式异常',
  2: '中介/诱导',
  3: '服务违规',
  4: '订单争议'
};

const reportTargetTypeText = {
  1: '用户',
  3: '订单'
};

const memberText = {
  0: '普通',
  1: '白银',
  2: '黄金',
  3: '黑金'
};

const demandStatusText = {
  0: '下架',
  1: '招募中',
  2: '已满员',
  3: '已完成',
  4: '已取消'
};

const demandTypeText = {
  1: '短期',
  2: '长期'
};

const orderStatusText = {
  0: '待打卡',
  1: '服务中',
  2: '待确认',
  3: '已完成',
  4: '已取消',
  5: '已违约',
  6: '已退款'
};

const orderTypeText = {
  1: '需求订单',
  2: '服务订单'
};

const momentStatusText = {
  0: '隐藏',
  1: '显示'
};

function showAdmin() {
  loginView.classList.add('hidden');
  adminView.classList.remove('hidden');
  switchView(state.view, false);
}

function showLogin() {
  adminView.classList.add('hidden');
  loginView.classList.remove('hidden');
}

/** 按角色隐藏需要超级管理员权限的菜单项 */
function applyRoleVisibility() {
  const isSuper = state.role === 1;
  navItems.forEach(item => {
    if (item.dataset.requires === 'super' && !isSuper) {
      item.classList.add('hidden');
    } else {
      item.classList.remove('hidden');
    }
  });
}

/** 更新侧边栏管理员名称与角色 */
function updateAdminMeta() {
  if (adminNameEl) adminNameEl.textContent = state.adminName || 'Admin';
  if (adminRoleEl) {
    adminRoleEl.textContent = state.role === 1 ? '超级管理员'
      : (state.role === 2 ? '普通管理员' : '管理员');
  }
}

/** 若当前视图对应菜单被隐藏（普通管理员），则切换到第一个可见菜单 */
function ensureVisibleView() {
  const active = document.querySelector('.nav-item[data-view="' + state.view + '"]');
  if (active && active.classList.contains('hidden')) {
    const firstVisible = Array.from(navItems).find(it => !it.classList.contains('hidden'));
    if (firstVisible) state.view = firstVisible.dataset.view;
  }
}

async function request(path, options = {}) {
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {})
  };

  if (state.token) {
    headers.Authorization = `Bearer ${state.token}`;
  }

  let response;
  try {
    response = await fetch(`${API_BASE}${path}`, {
      ...options,
      headers
    });
  } catch (networkError) {
    throw new Error('网络连接失败，请检查后端服务是否启动');
  }

  // 仅 401 HTTP 状态码触发退出（拦截器返回）
  if (response.status === 401) {
    logout();
    throw new Error('登录已失效，请重新登录');
  }

  let payload;
  try {
    payload = await response.json();
  } catch (parseError) {
    throw new Error('服务器返回异常，请稍后重试');
  }

  // JSON 中的 401 code 也触发退出
  if (payload.code === 401) {
    logout();
    throw new Error(payload.msg || '登录已失效');
  }

  return payload;
}

async function login(event) {
  event.preventDefault();
  loginError.textContent = '';

  try {
    const payload = await request('/api/admin/auth/login', {
      method: 'POST',
      body: JSON.stringify({
        username: username.value.trim(),
        password: password.value
      })
    });

    if (payload.code !== 200) {
      loginError.textContent = payload.msg || '登录失败';
      return;
    }

    state.token = payload.data.token;
    sessionStorage.setItem(TOKEN_KEY, state.token);
    state.role = payload.data.role;
    state.adminName = payload.data.nickname || 'Admin';
    sessionStorage.setItem('anyskills_admin_role', state.role || '');
    sessionStorage.setItem('anyskills_admin_name', state.adminName || '');
    applyRoleVisibility();
    ensureVisibleView();
    updateAdminMeta();
    showAdmin();
    await loadCurrentView();
    refreshSidebarBadges();
  } catch (error) {
    loginError.textContent = error.message || '服务不可用';
  }
}

function switchView(view, shouldLoad = true) {
  state.view = view;
  navItems.forEach(item => item.classList.toggle('active', item.dataset.view === view));
  withdrawPanel.classList.toggle('hidden', view !== 'withdraw');
  authPanel.classList.toggle('hidden', view !== 'auth');
  reportPanel.classList.toggle('hidden', view !== 'report');
  userPanel.classList.toggle('hidden', view !== 'user');
  demandPanel.classList.toggle('hidden', view !== 'demand');
  orderPanel.classList.toggle('hidden', view !== 'order');
  servicePanel.classList.toggle('hidden', view !== 'service');
  momentPanel.classList.toggle('hidden', view !== 'moment');
  evaluationPanel.classList.toggle('hidden', view !== 'evaluation');
  categoryPanel.classList.toggle('hidden', view !== 'category');
  bannerPanel.classList.toggle('hidden', view !== 'banner');
  managersPanel.classList.toggle('hidden', view !== 'managers');
  refundPanel.classList.toggle('hidden', view !== 'refund');
  announcementPanel.classList.toggle('hidden', view !== 'announcement');
  riskPanel.classList.toggle('hidden', view !== 'risk');
  memberPanel.classList.toggle('hidden', view !== 'member');
  statsPanel.classList.toggle('hidden', view !== 'stats');
  operationLogPanel.classList.toggle('hidden', view !== 'operationLog');
  if (state.token && shouldLoad) {
    loadCurrentView();
  }
}

function loadCurrentView() {
  if (state.view === 'auth') {
    return loadAuths();
  }
  if (state.view === 'report') {
    return loadReports();
  }
  if (state.view === 'user') {
    return loadUsers();
  }
  if (state.view === 'demand') {
    return loadDemands();
  }
  if (state.view === 'order') {
    return loadOrders();
  }
  if (state.view === 'service') {
    return loadServices();
  }
  if (state.view === 'moment') {
    return loadMoments();
  }
  if (state.view === 'evaluation') {
    return loadEvaluations();
  }
  if (state.view === 'category') {
    return loadCategories();
  }
  if (state.view === 'banner') {
    return loadBanners();
  }
  if (state.view === 'stats') {
    return loadStats();
  }
  if (state.view === 'operationLog') {
    return loadOperationLogs();
  }
  if (state.view === 'managers') {
    return loadManagers();
  }
  if (state.view === 'refund') {
    return loadRefunds();
  }
  if (state.view === 'announcement') {
    return loadAnnouncements();
  }
  if (state.view === 'risk') {
    return loadRisks();
  }
  if (state.view === 'member') {
    return loadMembers();
  }
  return loadWithdraws();
}

function buildReportQuery() {
  const params = new URLSearchParams({
    page: String(state.reportPage),
    size: String(state.reportSize)
  });

  if (reportStatusFilter.value) {
    params.set('status', reportStatusFilter.value);
  }
  if (reportTypeFilter.value) {
    params.set('type', reportTypeFilter.value);
  }
  if (reportTargetTypeFilter.value) {
    params.set('targetType', reportTargetTypeFilter.value);
  }
  if (reportUserIdFilter.value.trim()) {
    params.set('userId', reportUserIdFilter.value.trim());
  }

  return params.toString();
}

async function loadReports() {
  const payload = await request(`/api/admin/report/list?${buildReportQuery()}`);
  if (payload.code !== 200) {
    alert(payload.msg || '加载失败');
    return;
  }

  const pageData = payload.data || {};
  const records = pageData.records || [];
  state.reportTotal = pageData.total || 0;

  reportTotalCount.textContent = String(state.reportTotal);
  reportPageInfo.textContent = `${state.reportPage} / ${Math.max(1, Math.ceil(state.reportTotal / state.reportSize))}`;
  prevReportPageBtn.disabled = state.reportPage <= 1;
  nextReportPageBtn.disabled = state.reportPage >= Math.ceil(state.reportTotal / state.reportSize);

  reportRows.innerHTML = records.map(renderReportRow).join('');
  reportEmptyState.classList.toggle('hidden', records.length > 0);
}

function buildAuthQuery() {
  const params = new URLSearchParams({
    page: String(state.authPage),
    size: String(state.authSize)
  });

  if (authStatusFilter.value) {
    params.set('status', authStatusFilter.value);
  }
  if (authTypeFilter.value) {
    params.set('authType', authTypeFilter.value);
  }
  if (authUserIdFilter.value.trim()) {
    params.set('userId', authUserIdFilter.value.trim());
  }

  return params.toString();
}

async function loadAuths() {
  const payload = await request(`/api/admin/user-auth/list?${buildAuthQuery()}`);
  if (payload.code !== 200) {
    alert(payload.msg || '加载失败');
    return;
  }

  const pageData = payload.data || {};
  const records = pageData.records || [];
  state.authTotal = pageData.total || 0;

  authTotalCount.textContent = String(state.authTotal);
  authPageInfo.textContent = `${state.authPage} / ${Math.max(1, Math.ceil(state.authTotal / state.authSize))}`;
  prevAuthPageBtn.disabled = state.authPage <= 1;
  nextAuthPageBtn.disabled = state.authPage >= Math.ceil(state.authTotal / state.authSize);

  authRows.innerHTML = records.map(renderAuthRow).join('');
  authEmptyState.classList.toggle('hidden', records.length > 0);
}

function buildWithdrawQuery() {
  const params = new URLSearchParams({
    page: String(state.page),
    size: String(state.size)
  });

  if (statusFilter.value) {
    params.set('status', statusFilter.value);
  }
  if (accountTypeFilter.value) {
    params.set('accountType', accountTypeFilter.value);
  }
  if (userIdFilter.value.trim()) {
    params.set('userId', userIdFilter.value.trim());
  }

  return params.toString();
}

async function loadWithdraws() {
  const payload = await request(`/api/admin/withdraw/list?${buildWithdrawQuery()}`);
  if (payload.code !== 200) {
    alert(payload.msg || '加载失败');
    return;
  }

  const pageData = payload.data || {};
  const records = pageData.records || [];
  state.total = pageData.total || 0;

  totalCount.textContent = String(state.total);
  pageInfo.textContent = `${state.page} / ${Math.max(1, Math.ceil(state.total / state.size))}`;
  prevPageBtn.disabled = state.page <= 1;
  nextPageBtn.disabled = state.page >= Math.ceil(state.total / state.size);

  withdrawRows.innerHTML = records.map(renderRow).join('');
  emptyState.classList.toggle('hidden', records.length > 0);
}

function buildUserQuery() {
  const params = new URLSearchParams({
    page: String(state.userPage),
    size: String(state.userSize)
  });

  if (userStatusFilter.value) {
    params.set('status', userStatusFilter.value);
  }
  if (userKeywordFilter.value.trim()) {
    params.set('keyword', userKeywordFilter.value.trim());
  }

  return params.toString();
}

async function loadUsers() {
  const payload = await request(`/api/admin/user/list?${buildUserQuery()}`);
  if (payload.code !== 200) {
    alert(payload.msg || '加载失败');
    return;
  }

  const pageData = payload.data || {};
  const records = pageData.records || [];
  state.userTotal = pageData.total || 0;

  userTotalCount.textContent = String(state.userTotal);
  userPageInfo.textContent = `${state.userPage} / ${Math.max(1, Math.ceil(state.userTotal / state.userSize))}`;
  prevUserPageBtn.disabled = state.userPage <= 1;
  nextUserPageBtn.disabled = state.userPage >= Math.ceil(state.userTotal / state.userSize);

  userRows.innerHTML = records.map(renderUserRow).join('');
  userEmptyState.classList.toggle('hidden', records.length > 0);
}

function buildDemandQuery() {
  const params = new URLSearchParams({
    page: String(state.demandPage),
    size: String(state.demandSize)
  });

  if (demandStatusFilter.value) {
    params.set('status', demandStatusFilter.value);
  }
  if (demandUserIdFilter.value.trim()) {
    params.set('userId', demandUserIdFilter.value.trim());
  }
  if (demandKeywordFilter.value.trim()) {
    params.set('keyword', demandKeywordFilter.value.trim());
  }

  return params.toString();
}

async function loadDemands() {
  const payload = await request(`/api/admin/demand/list?${buildDemandQuery()}`);
  if (payload.code !== 200) {
    alert(payload.msg || '加载失败');
    return;
  }

  const pageData = payload.data || {};
  const records = pageData.records || [];
  state.demandTotal = pageData.total || 0;

  demandTotalCount.textContent = String(state.demandTotal);
  demandPageInfo.textContent = `${state.demandPage} / ${Math.max(1, Math.ceil(state.demandTotal / state.demandSize))}`;
  prevDemandPageBtn.disabled = state.demandPage <= 1;
  nextDemandPageBtn.disabled = state.demandPage >= Math.ceil(state.demandTotal / state.demandSize);

  demandRows.innerHTML = records.map(renderDemandRow).join('');
  demandEmptyState.classList.toggle('hidden', records.length > 0);
}

function buildOrderQuery() {
  const params = new URLSearchParams({
    page: String(state.orderPage),
    size: String(state.orderSize)
  });

  if (orderStatusFilter.value) {
    params.set('status', orderStatusFilter.value);
  }
  if (orderTypeFilter.value) {
    params.set('orderType', orderTypeFilter.value);
  }
  if (orderUserIdFilter.value.trim()) {
    params.set('userId', orderUserIdFilter.value.trim());
  }
  if (orderKeywordFilter.value.trim()) {
    params.set('keyword', orderKeywordFilter.value.trim());
  }

  return params.toString();
}

async function loadOrders() {
  const payload = await request(`/api/admin/order/list?${buildOrderQuery()}`);
  if (payload.code !== 200) {
    alert(payload.msg || '加载失败');
    return;
  }

  const pageData = payload.data || {};
  const records = pageData.records || [];
  state.orderTotal = pageData.total || 0;

  orderTotalCount.textContent = String(state.orderTotal);
  orderPageInfo.textContent = `${state.orderPage} / ${Math.max(1, Math.ceil(state.orderTotal / state.orderSize))}`;
  prevOrderPageBtn.disabled = state.orderPage <= 1;
  nextOrderPageBtn.disabled = state.orderPage >= Math.ceil(state.orderTotal / state.orderSize);

  orderRows.innerHTML = records.map(renderOrderRow).join('');
  orderEmptyState.classList.toggle('hidden', records.length > 0);
}

const serviceStatusText = { 0: '下架', 1: '上架' };
const serviceLevelText = { 0: '普通', 1: '官方认证', 2: '名人服务' };
const evalRoleText = { 1: '需求方评价', 2: '服务方评价' };
const categoryTypeText = { 1: '需求', 2: '服务', 3: '通用' };
const EXPORT_SIZE = 10000;

function buildExportQuery(query) {
  const params = new URLSearchParams(query);
  params.set('page', '1');
  params.set('size', String(EXPORT_SIZE));
  return params.toString();
}

function csvCell(value) {
  const text = value === null || value === undefined ? '' : String(value);
  return `"${text.replace(/"/g, '""').replace(/\r?\n/g, ' ')}"`;
}

function downloadCsv(filename, columns, rows) {
  const header = columns.map(col => csvCell(col.label)).join(',');
  const body = rows.map(row => columns.map(col => {
    const value = typeof col.value === 'function' ? col.value(row) : row[col.value];
    return csvCell(value);
  }).join(',')).join('\n');
  const blob = new Blob(['\ufeff' + header + (body ? '\n' + body : '')], { type: 'text/csv;charset=utf-8;' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = `${filename}-${new Date().toISOString().slice(0, 10)}.csv`;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
}

async function exportPagedCsv(config) {
  const trigger = config.button;
  if (!trigger) return;
  const originText = trigger.textContent;
  trigger.disabled = true;
  trigger.textContent = '导出中...';
  try {
    const payload = await request(`${config.path}?${buildExportQuery(config.query())}`);
    if (payload.code !== 200) {
      alert(payload.msg || '导出失败');
      return;
    }
    const pageData = payload.data || {};
    const rows = pageData.records || [];
    downloadCsv(config.filename, config.columns, rows);
    if ((pageData.total || 0) > EXPORT_SIZE) {
      alert(`当前筛选共有 ${pageData.total} 条，本次已导出前 ${EXPORT_SIZE} 条，请缩小筛选范围后分批导出。`);
    }
  } catch (error) {
    alert(error.message || '导出失败');
  } finally {
    trigger.disabled = false;
    trigger.textContent = originText;
  }
}

async function exportListCsv(config) {
  const trigger = config.button;
  if (!trigger) return;
  const originText = trigger.textContent;
  trigger.disabled = true;
  trigger.textContent = '导出中...';
  try {
    const payload = await request(config.path());
    if (payload.code !== 200) {
      alert(payload.msg || '导出失败');
      return;
    }
    downloadCsv(config.filename, config.columns, payload.data || []);
  } catch (error) {
    alert(error.message || '导出失败');
  } finally {
    trigger.disabled = false;
    trigger.textContent = originText;
  }
}

function registerExportHandlers() {
  exportWithdrawBtn?.addEventListener('click', () => exportPagedCsv({
    button: exportWithdrawBtn,
    path: '/api/admin/withdraw/list',
    query: buildWithdrawQuery,
    filename: '提现申请',
    columns: [
      { label: '申请单号', value: 'withdrawNo' },
      { label: '用户ID', value: 'userId' },
      { label: '收款人', value: 'realName' },
      { label: '收款账号', value: 'accountNo' },
      { label: '账户类型', value: row => accountText[row.accountType] || row.accountType },
      { label: '金额', value: 'amount' },
      { label: '手续费', value: 'fee' },
      { label: '到账金额', value: 'actualAmount' },
      { label: '状态', value: row => statusText[row.status] || row.status },
      { label: '申请时间', value: row => fmtTime(row.createTime) }
    ]
  }));

  exportAuthBtn?.addEventListener('click', () => exportPagedCsv({
    button: exportAuthBtn,
    path: '/api/admin/user-auth/list',
    query: buildAuthQuery,
    filename: '认证记录',
    columns: [
      { label: 'ID', value: 'id' },
      { label: '用户ID', value: 'userId' },
      { label: '昵称', value: 'nickname' },
      { label: '类型', value: row => authTypeText[row.authType] || row.authType },
      { label: '姓名', value: 'realName' },
      { label: '证件号', value: 'idCard' },
      { label: '状态', value: row => authStatusText[row.auditStatus] || row.auditStatus },
      { label: '备注', value: 'auditRemark' },
      { label: '更新时间', value: row => fmtTime(row.updateTime || row.createTime) }
    ]
  }));

  exportReportBtn?.addEventListener('click', () => exportPagedCsv({
    button: exportReportBtn,
    path: '/api/admin/report/list',
    query: buildReportQuery,
    filename: '举报申诉',
    columns: [
      { label: 'ID', value: 'id' },
      { label: '对象类型', value: row => reportTargetTypeText[row.targetType] || row.targetType },
      { label: '问题类型', value: row => reportTypeText[row.type] || row.type },
      { label: '举报方ID', value: 'reporterId' },
      { label: '被举报方ID', value: 'reportedId' },
      { label: '对象标题', value: 'targetTitle' },
      { label: '内容', value: 'content' },
      { label: '状态', value: row => reportStatusText[row.status] || row.status },
      { label: '审核备注', value: 'auditRemark' },
      { label: '提交时间', value: row => fmtTime(row.createTime) }
    ]
  }));

  exportUserBtn?.addEventListener('click', () => exportPagedCsv({
    button: exportUserBtn,
    path: '/api/admin/user/list',
    query: buildUserQuery,
    filename: '用户列表',
    columns: [
      { label: '用户ID', value: 'id' },
      { label: '昵称', value: 'nickname' },
      { label: '手机号', value: 'phone' },
      { label: '会员等级', value: row => memberText[row.memberLevel] || row.memberLevel },
      { label: '信用分', value: 'creditScore' },
      { label: '违约次数', value: 'violationCount' },
      { label: '状态', value: row => userStatusText[row.status] || row.status },
      { label: '邀请码', value: 'inviteCode' },
      { label: '邀请人ID', value: 'inviterId' },
      { label: '注册时间', value: row => fmtTime(row.createTime) }
    ]
  }));

  exportDemandBtn?.addEventListener('click', () => exportPagedCsv({
    button: exportDemandBtn,
    path: '/api/admin/demand/list',
    query: buildDemandQuery,
    filename: '需求列表',
    columns: [
      { label: '需求编号', value: 'demandNo' },
      { label: '标题', value: 'title' },
      { label: '发布人ID', value: 'userId' },
      { label: '发布人', value: 'userNickname' },
      { label: '类型', value: row => demandTypeText[row.demandType] || row.demandType },
      { label: '悬赏金额', value: 'rewardAmount' },
      { label: '报名人数', value: 'enrollCount' },
      { label: '报名上限', value: 'enrollLimit' },
      { label: '状态', value: row => demandStatusText[row.status] || row.status },
      { label: '浏览量', value: 'viewCount' },
      { label: '发布时间', value: row => fmtTime(row.createTime) }
    ]
  }));

  exportOrderBtn?.addEventListener('click', () => exportPagedCsv({
    button: exportOrderBtn,
    path: '/api/admin/order/list',
    query: buildOrderQuery,
    filename: '订单列表',
    columns: [
      { label: '订单编号', value: 'orderNo' },
      { label: '类型', value: row => orderTypeText[row.orderType] || row.orderType },
      { label: '需求方ID', value: 'demanderId' },
      { label: '需求方', value: 'demanderNickname' },
      { label: '服务方ID', value: 'providerId' },
      { label: '服务方', value: 'providerNickname' },
      { label: '金额', value: 'amount' },
      { label: '佣金', value: 'commission' },
      { label: '服务方收入', value: 'providerIncome' },
      { label: '状态', value: row => orderStatusText[row.status] || row.status },
      { label: '创建时间', value: row => fmtTime(row.createTime) },
      { label: '完成时间', value: row => fmtTime(row.completeTime) }
    ]
  }));

  exportServiceBtn?.addEventListener('click', () => exportPagedCsv({
    button: exportServiceBtn,
    path: '/api/admin/service/list',
    query: buildServiceQuery,
    filename: '服务列表',
    columns: [
      { label: '服务编号', value: 'serviceNo' },
      { label: '标题', value: 'title' },
      { label: '发布人ID', value: 'userId' },
      { label: '发布人', value: 'userNickname' },
      { label: '价格', value: 'price' },
      { label: '状态', value: row => serviceStatusText[row.status] || row.status },
      { label: '浏览量', value: 'viewCount' },
      { label: '订单数', value: 'orderCount' },
      { label: '评分', value: 'rating' },
      { label: '发布时间', value: row => fmtTime(row.createTime) }
    ]
  }));

  exportMomentBtn?.addEventListener('click', () => exportPagedCsv({
    button: exportMomentBtn,
    path: '/api/admin/moment/list',
    query: buildMomentQuery,
    filename: '动态列表',
    columns: [
      { label: '动态ID', value: 'id' },
      { label: '发布人ID', value: 'userId' },
      { label: '发布人', value: 'userNickname' },
      { label: '内容', value: 'content' },
      { label: '点赞数', value: 'likeCount' },
      { label: '评论数', value: 'commentCount' },
      { label: '打赏数', value: 'rewardCount' },
      { label: '状态', value: row => momentStatusText[row.status] || row.status },
      { label: '发布时间', value: row => fmtTime(row.createTime) }
    ]
  }));

  exportEvaluationBtn?.addEventListener('click', () => exportPagedCsv({
    button: exportEvaluationBtn,
    path: '/api/admin/evaluation/list',
    query: buildEvalQuery,
    filename: '评价列表',
    columns: [
      { label: 'ID', value: 'id' },
      { label: '订单ID', value: 'orderId' },
      { label: '评价方ID', value: 'evaluatorId' },
      { label: '评价方', value: 'evaluatorNickname' },
      { label: '被评价方ID', value: 'evaluateeId' },
      { label: '被评价方', value: 'evaluateeNickname' },
      { label: '角色', value: row => evalRoleText[row.role] || row.role },
      { label: '评分', value: 'rating' },
      { label: '内容', value: 'content' },
      { label: '匿名', value: row => row.anonymous === 1 ? '是' : '否' },
      { label: '评价时间', value: row => fmtTime(row.createTime) }
    ]
  }));

  exportCategoryBtn?.addEventListener('click', () => exportListCsv({
    button: exportCategoryBtn,
    path: () => `/api/admin/category/list${categoryTypeFilter.value ? '?type=' + categoryTypeFilter.value : ''}`,
    filename: '类别列表',
    columns: [
      { label: 'ID', value: 'id' },
      { label: '名称', value: 'name' },
      { label: '类型', value: row => categoryTypeText[row.type] || row.type },
      { label: '排序', value: 'sort' },
      { label: '状态', value: row => row.status === 1 ? '启用' : '停用' },
      { label: '创建时间', value: row => fmtTime(row.createTime) }
    ]
  }));

  exportTrendBtn?.addEventListener('click', async () => {
    const trigger = exportTrendBtn;
    const originText = trigger.textContent;
    trigger.disabled = true;
    trigger.textContent = '导出中...';
    try {
      const days = trendDaysSelect ? trendDaysSelect.value : '7';
      const payload = await request(`/api/admin/stats/trend?days=${days}`);
      if (payload.code !== 200) { alert(payload.msg || '导出失败'); return; }
      downloadCsv('趋势数据', [
        { label: '日期', value: 'date' },
        { label: '新增用户', value: 'newUserCount' },
        { label: '新增订单', value: 'newOrderCount' },
        { label: '订单金额', value: 'orderAmount' }
      ], (payload.data && payload.data.trends) || []);
    } catch (error) {
      alert(error.message || '导出失败');
    } finally {
      trigger.disabled = false;
      trigger.textContent = originText;
    }
  });

  exportOperationLogBtn?.addEventListener('click', () => exportPagedCsv({
    button: exportOperationLogBtn,
    path: '/api/admin/operation-log/list',
    query: buildOperationLogQuery,
    filename: '操作日志',
    columns: [
      { label: 'ID', value: 'id' },
      { label: '管理员ID', value: 'adminId' },
      { label: '模块', value: 'module' },
      { label: '动作', value: 'action' },
      { label: '对象类型', value: 'targetType' },
      { label: '对象ID', value: 'targetId' },
      { label: '备注', value: 'remark' },
      { label: '时间', value: row => fmtTime(row.createTime) }
    ]
  }));
}

function buildServiceQuery() {
  const params = new URLSearchParams({ page: String(state.servicePage), size: String(state.serviceSize) });
  if (serviceStatusFilter.value) params.set('status', serviceStatusFilter.value);
  if (serviceUserIdFilter.value.trim()) params.set('userId', serviceUserIdFilter.value.trim());
  if (serviceKeywordFilter.value.trim()) params.set('keyword', serviceKeywordFilter.value.trim());
  return params.toString();
}

async function loadServices() {
  const payload = await request(`/api/admin/service/list?${buildServiceQuery()}`);
  if (payload.code !== 200) { alert(payload.msg || '加载失败'); return; }
  const pageData = payload.data || {};
  const records = pageData.records || [];
  state.serviceTotal = pageData.total || 0;
  serviceTotalCount.textContent = String(state.serviceTotal);
  servicePageInfo.textContent = `${state.servicePage} / ${Math.max(1, Math.ceil(state.serviceTotal / state.serviceSize))}`;
  prevServicePageBtn.disabled = state.servicePage <= 1;
  nextServicePageBtn.disabled = state.servicePage >= Math.ceil(state.serviceTotal / state.serviceSize);
  serviceRows.innerHTML = records.map(renderServiceRow).join('');
  serviceEmptyState.classList.toggle('hidden', records.length > 0);
}

function buildMomentQuery() {
  const params = new URLSearchParams({ page: String(state.momentPage), size: String(state.momentSize) });
  if (momentStatusFilter.value) params.set('status', momentStatusFilter.value);
  if (momentUserIdFilter.value.trim()) params.set('userId', momentUserIdFilter.value.trim());
  if (momentKeywordFilter.value.trim()) params.set('keyword', momentKeywordFilter.value.trim());
  return params.toString();
}

async function loadMoments() {
  const payload = await request(`/api/admin/moment/list?${buildMomentQuery()}`);
  if (payload.code !== 200) { alert(payload.msg || '加载失败'); return; }
  const pageData = payload.data || {};
  const records = pageData.records || [];
  state.momentTotal = pageData.total || 0;
  momentTotalCount.textContent = String(state.momentTotal);
  momentPageInfo.textContent = `${state.momentPage} / ${Math.max(1, Math.ceil(state.momentTotal / state.momentSize))}`;
  prevMomentPageBtn.disabled = state.momentPage <= 1;
  nextMomentPageBtn.disabled = state.momentPage >= Math.ceil(state.momentTotal / state.momentSize);
  momentRows.innerHTML = records.map(renderMomentRow).join('');
  momentEmptyState.classList.toggle('hidden', records.length > 0);
}

function renderMomentRow(row) {
  const created = row.createTime ? row.createTime.replace('T', ' ') : '-';
  const statusClass = row.status === 1 ? 'status-normal' : 'status-banned';
  const content = row.content || '-';
  return `<tr>
    <td>${row.id}</td>
    <td title="ID: ${row.userId}">${escapeHtml(row.userNickname || ('用户' + row.userId))}</td>
    <td class="text-cell" title="${escapeHtml(content)}">${escapeHtml(content)}</td>
    <td>${renderMomentImages(row.images || [])}</td>
    <td>${row.likeCount ?? 0}赞 / ${row.commentCount ?? 0}评 / ${row.rewardCount ?? 0}赏</td>
    <td><span class="status ${statusClass}">${momentStatusText[row.status] || '-'}</span></td>
    <td>${created}</td>
    <td><div class="row-actions">
      <button data-moment-detail="${row.id}">详情</button>
      <button class="danger" data-moment-status="0" data-id="${row.id}" ${row.status === 0 ? 'disabled' : ''}>隐藏</button>
      <button class="done" data-moment-status="1" data-id="${row.id}" ${row.status === 1 ? 'disabled' : ''}>恢复</button>
    </div></td>
  </tr>`;
}

function renderMomentImages(images) {
  if (!images.length) {
    return '-';
  }
  return `<div class="thumbs">${images.slice(0, 3).map(url => `
    <button class="thumb-button" type="button" data-image-url="${escapeHtml(url)}">
      <img src="${escapeHtml(url)}" alt="动态图片">
    </button>
  `).join('')}</div>`;
}

async function updateMomentStatus(id, status) {
  const label = status === 0 ? '隐藏' : '恢复';
  if (!confirm(`确认${label}该动态？`)) return;
  const payload = await request(`/api/admin/moment/${id}/status`, { method: 'POST', body: JSON.stringify({ status }) });
  if (payload.code !== 200) { alert(payload.msg || '操作失败'); return; }
  await loadMoments();
}

function renderServiceRow(row) {
  const created = row.createTime ? row.createTime.replace('T', ' ') : '-';
  const statusClass = row.status === 1 ? 'status-normal' : 'status-banned';
  return `<tr>
    <td>${escapeHtml(row.serviceNo || '-')}</td>
    <td title="${escapeHtml(row.title || '-')}">${escapeHtml(row.title || '-')}</td>
    <td title="ID: ${row.userId}">${escapeHtml(row.userNickname || ('用户' + row.userId))}</td>
    <td>${formatMoney(row.price)}</td>
    <td><span class="status status-normal">${serviceLevelText[row.serviceLevel ?? row.level ?? 0] || '普通'}</span></td>
    <td><span class="status ${statusClass}">${serviceStatusText[row.status] || '-'}</span></td>
    <td>${row.viewCount ?? 0}</td>
    <td>${row.orderCount ?? 0}</td>
    <td>${row.rating ?? '-'}</td>
    <td>${created}</td>
    <td><div class="row-actions">
      <button data-service-detail="${row.id}">详情</button>
      <button class="danger" data-service-status="0" data-id="${row.id}" ${row.status === 0 ? 'disabled' : ''}>下架</button>
      <button class="done" data-service-status="1" data-id="${row.id}" ${row.status === 1 ? 'disabled' : ''}>上架</button>
      <button data-service-level="0" data-id="${row.id}">普通</button>
      <button data-service-level="1" data-id="${row.id}">官方</button>
      <button data-service-level="2" data-id="${row.id}">名人</button>
    </div></td>
  </tr>`;
}

async function updateServiceItemStatus(id, status) {
  const label = status === 0 ? '下架' : '上架';
  if (!confirm(`确认${label}该服务？`)) return;
  const payload = await request(`/api/admin/service/${id}/status`, { method: 'POST', body: JSON.stringify({ status }) });
  if (payload.code !== 200) { alert(payload.msg || '操作失败'); return; }
  await loadServices();
}

async function updateServiceItemLevel(id, level) {
  const label = serviceLevelText[level] || '普通';
  if (!confirm(`确认将该服务设置为${label}？`)) return;
  const payload = await request(`/api/admin/service/${id}/level`, {
    method: 'POST',
    body: JSON.stringify({ level })
  });
  if (payload.code !== 200) { alert(payload.msg || '操作失败'); return; }
  await loadServices();
}

function buildEvalQuery() {
  const params = new URLSearchParams({ page: String(state.evalPage), size: String(state.evalSize) });
  if (evalOrderIdFilter.value.trim()) params.set('orderId', evalOrderIdFilter.value.trim());
  if (evalUserIdFilter.value.trim()) params.set('userId', evalUserIdFilter.value.trim());
  return params.toString();
}

async function loadEvaluations() {
  const payload = await request(`/api/admin/evaluation/list?${buildEvalQuery()}`);
  if (payload.code !== 200) { alert(payload.msg || '加载失败'); return; }
  const pageData = payload.data || {};
  const records = pageData.records || [];
  state.evalTotal = pageData.total || 0;
  evalTotalCount.textContent = String(state.evalTotal);
  evalPageInfo.textContent = `${state.evalPage} / ${Math.max(1, Math.ceil(state.evalTotal / state.evalSize))}`;
  prevEvalPageBtn.disabled = state.evalPage <= 1;
  nextEvalPageBtn.disabled = state.evalPage >= Math.ceil(state.evalTotal / state.evalSize);
  evalRows.innerHTML = records.map(renderEvalRow).join('');
  evalEmptyState.classList.toggle('hidden', records.length > 0);
}

function renderEvalRow(row) {
  const created = row.createTime ? row.createTime.replace('T', ' ') : '-';
  return `<tr>
    <td>${row.id}</td>
    <td>${row.orderId || '-'}</td>
    <td title="ID: ${row.evaluatorId}">${escapeHtml(row.evaluatorNickname || ('用户' + row.evaluatorId))}</td>
    <td title="ID: ${row.evaluateeId}">${escapeHtml(row.evaluateeNickname || ('用户' + row.evaluateeId))}</td>
    <td>${evalRoleText[row.role] || '-'}</td>
    <td>${row.rating ?? '-'}</td>
    <td class="text-cell" title="${escapeHtml(row.content || '')}">${escapeHtml(row.content || '-')}</td>
    <td>${row.anonymous === 1 ? '是' : '否'}</td>
    <td>${created}</td>
    <td><div class="row-actions">
      <button class="danger" data-eval-delete="${row.id}">删除</button>
    </div></td>
  </tr>`;
}

async function deleteEvaluation(id) {
  if (!confirm('确认删除该评价？删除后不可恢复。')) return;
  const payload = await request(`/api/admin/evaluation/${id}`, { method: 'DELETE' });
  if (payload.code !== 200) { alert(payload.msg || '删除失败'); return; }
  await loadEvaluations();
}

async function loadCategories() {
  const typeParam = categoryTypeFilter.value ? `?type=${categoryTypeFilter.value}` : '';
  const payload = await request(`/api/admin/category/list${typeParam}`);
  if (payload.code !== 200) { alert(payload.msg || '加载失败'); return; }
  const records = payload.data || [];
  categoryRows.innerHTML = records.map(renderCategoryRow).join('');
  categoryEmptyState.classList.toggle('hidden', records.length > 0);
}

function renderCategoryRow(row) {
  const created = row.createTime ? row.createTime.replace('T', ' ') : '-';
  const statusClass = row.status === 1 ? 'status-normal' : 'status-banned';
  return `<tr>
    <td>${row.id}</td>
    <td>${escapeHtml(row.name || '-')}</td>
    <td>${categoryTypeText[row.type] || '-'}</td>
    <td>${row.sort ?? 0}</td>
    <td><span class="status ${statusClass}">${row.status === 1 ? '启用' : '停用'}</span></td>
    <td>${created}</td>
    <td><div class="row-actions">
      <button data-category-edit='${JSON.stringify(row).replace(/'/g, "&#039;")}'>编辑</button>
      <button class="danger" data-category-delete="${row.id}">删除</button>
    </div></td>
  </tr>`;
}

function resetCategoryForm() {
  categoryIdInput.value = '';
  categoryNameInput.value = '';
  categoryTypeInput.value = '1';
  categorySortInput.value = '0';
  categoryStatusInput.value = '1';
  categoryFormTitle.textContent = '新增类别';
}

function fillCategoryForm(row) {
  categoryIdInput.value = row.id;
  categoryNameInput.value = row.name || '';
  categoryTypeInput.value = row.type || '1';
  categorySortInput.value = row.sort ?? 0;
  categoryStatusInput.value = row.status ?? 1;
  categoryFormTitle.textContent = '编辑类别';
}

async function saveCategory(event) {
  event.preventDefault();
  const id = categoryIdInput.value;
  const body = {
    name: categoryNameInput.value.trim(),
    type: Number(categoryTypeInput.value),
    sort: Number(categorySortInput.value),
    status: Number(categoryStatusInput.value)
  };
  if (!body.name) { alert('类别名称不能为空'); return; }
  const isEdit = !!id;
  const url = isEdit ? `/api/admin/category/${id}` : '/api/admin/category';
  const method = isEdit ? 'PUT' : 'POST';
  const payload = await request(url, { method, body: JSON.stringify(body) });
  if (payload.code !== 200) { alert(payload.msg || '保存失败'); return; }
  resetCategoryForm();
  await loadCategories();
}

async function deleteCategory(id) {
  if (!confirm('确认删除该类别？')) return;
  const payload = await request(`/api/admin/category/${id}`, { method: 'DELETE' });
  if (payload.code !== 200) { alert(payload.msg || '删除失败'); return; }
  await loadCategories();
}

// ===== Banner管理 =====
async function loadBanners() {
  try {
    const payload = await request('/api/admin/banner/list');
    if (payload.code !== 200) { alert(payload.msg || '加载失败'); return; }
    const records = payload.data || [];
    bannerRows.innerHTML = records.map(renderBannerRow).join('');
    bannerEmptyState.classList.toggle('hidden', records.length > 0);
  } catch (err) {
    // 接口异常时清空列表并显示空态，避免未捕获异常导致页面卡死
    if (bannerRows) bannerRows.innerHTML = '';
    if (bannerEmptyState) bannerEmptyState.classList.remove('hidden');
  }
}

function renderBannerRow(row) {
  const statusClass = row.status === 1 ? 'status-normal' : 'status-banned';
  return `<tr>
    <td>${row.id}</td>
    <td>${escapeHtml(row.title || '-')}</td>
    <td><span style="word-break:break-all;font-size:12px">${escapeHtml(row.imageUrl || '-')}</span></td>
    <td><span style="word-break:break-all;font-size:12px">${escapeHtml(row.linkUrl || '-')}</span></td>
    <td>${row.sort ?? 0}</td>
    <td><span class="status ${statusClass}">${row.status === 1 ? '启用' : '禁用'}</span></td>
    <td><div class="row-actions">
      <button data-banner-toggle="${row.id}" data-status="${row.status === 1 ? 0 : 1}">${row.status === 1 ? '禁用' : '启用'}</button>
      <button data-banner-edit='${JSON.stringify(row).replace(/'/g, "&#039;")}'>编辑</button>
      <button class="danger" data-banner-delete="${row.id}">删除</button>
    </div></td>
  </tr>`;
}

function resetBannerForm() {
  bannerIdInput.value = '';
  bannerTitleInput.value = '';
  bannerImageUrlInput.value = '';
  bannerLinkUrlInput.value = '';
  bannerSortInput.value = '0';
  bannerStatusInput.value = '1';
  bannerFormTitle.textContent = '新增Banner';
}

function fillBannerForm(row) {
  bannerIdInput.value = row.id;
  bannerTitleInput.value = row.title || '';
  bannerImageUrlInput.value = row.imageUrl || '';
  bannerLinkUrlInput.value = row.linkUrl || '';
  bannerSortInput.value = row.sort ?? 0;
  bannerStatusInput.value = row.status ?? 1;
  bannerFormTitle.textContent = '编辑Banner';
}

async function saveBanner(event) {
  event.preventDefault();
  const id = bannerIdInput.value;
  const body = {
    title: bannerTitleInput.value.trim(),
    imageUrl: bannerImageUrlInput.value.trim(),
    linkUrl: bannerLinkUrlInput.value.trim() || null,
    sort: Number(bannerSortInput.value),
    status: Number(bannerStatusInput.value)
  };
  if (!body.title) { alert('标题不能为空'); return; }
  if (!body.imageUrl) { alert('图片URL不能为空'); return; }
  const isEdit = !!id;
  const url = isEdit ? `/api/admin/banner/${id}` : '/api/admin/banner';
  const method = isEdit ? 'PUT' : 'POST';
  const payload = await request(url, { method, body: JSON.stringify(body) });
  if (payload.code !== 200) { alert(payload.msg || '保存失败'); return; }
  resetBannerForm();
  await loadBanners();
}

async function deleteBanner(id) {
  if (!confirm('确认删除该Banner？')) return;
  const payload = await request(`/api/admin/banner/${id}`, { method: 'DELETE' });
  if (payload.code !== 200) { alert(payload.msg || '删除失败'); return; }
  await loadBanners();
}

async function toggleBannerStatus(id, status) {
  const payload = await request(`/api/admin/banner/${id}/status?status=${status}`, { method: 'PUT' });
  if (payload.code !== 200) { alert(payload.msg || '操作失败'); return; }
  await loadBanners();
}

async function loadStats() {
  const dashPayload = await request('/api/admin/stats/dashboard');
  const days = trendDaysSelect ? trendDaysSelect.value : '7';
  const trendPayload = await request(`/api/admin/stats/trend?days=${days}`);
  if (dashPayload.code !== 200) { alert(dashPayload.msg || '加载失败'); return; }
  const d = dashPayload.data || {};
  var cardsHtml = '';
  var cardData = [
    ['用户总数', d.totalUsers || 0],
    ['今日新增用户', d.todayNewUsers || 0],
    ['订单总数', d.totalOrders || 0],
    ['今日新增订单', d.todayNewOrders || 0],
    ['总交易额', formatMoney(d.totalAmount)],
    ['今日交易额', formatMoney(d.todayAmount)],
    ['需求总数', d.totalDemands || 0],
    ['服务总数', d.totalServices || 0],
    ['待审提现', d.pendingWithdraws || 0],
    ['待审认证', d.pendingAuths || 0]
  ];
  cardData.forEach(function(c) {
    cardsHtml += '<div><span>' + c[0] + '</span><strong>' + c[1] + '</strong></div>';
  });
  statsCards.innerHTML = cardsHtml;

  const trends = (trendPayload.data && trendPayload.data.trends) || [];
  var trendHtml = '';
  trends.forEach(function(t) {
    trendHtml += '<tr><td>' + escapeHtml(t.date) + '</td><td>' + (t.newUserCount || 0) + '</td><td>' + (t.newOrderCount || 0) + '</td><td>' + formatMoney(t.orderAmount) + '</td></tr>';
  });
  trendRows.innerHTML = trendHtml;
}

function buildOperationLogQuery() {
  const params = new URLSearchParams({ page: String(state.operationLogPage), size: String(state.operationLogSize) });
  if (operationLogModuleFilter.value.trim()) params.set('module', operationLogModuleFilter.value.trim());
  if (operationLogActionFilter.value.trim()) params.set('action', operationLogActionFilter.value.trim());
  if (operationLogAdminFilter.value.trim()) params.set('adminId', operationLogAdminFilter.value.trim());
  return params.toString();
}

async function loadOperationLogs() {
  const payload = await request(`/api/admin/operation-log/list?${buildOperationLogQuery()}`);
  if (payload.code !== 200) { alert(payload.msg || '加载失败'); return; }
  const pageData = payload.data || {};
  const records = pageData.records || [];
  state.operationLogTotal = pageData.total || 0;
  operationLogTotalCount.textContent = String(state.operationLogTotal);
  operationLogPageInfo.textContent = `${state.operationLogPage} / ${Math.max(1, Math.ceil(state.operationLogTotal / state.operationLogSize))}`;
  prevOperationLogPageBtn.disabled = state.operationLogPage <= 1;
  nextOperationLogPageBtn.disabled = state.operationLogPage >= Math.ceil(state.operationLogTotal / state.operationLogSize);
  operationLogRows.innerHTML = records.map(renderOperationLogRow).join('');
  operationLogEmptyState.classList.toggle('hidden', records.length > 0);
}

function renderOperationLogRow(row) {
  const created = row.createTime ? row.createTime.replace('T', ' ') : '-';
  const target = row.targetType ? `${row.targetType}${row.targetId ? ' #' + row.targetId : ''}` : '-';
  return `<tr>
    <td>${row.id}</td>
    <td>${row.adminId ?? '-'}</td>
    <td>${escapeHtml(row.module || '-')}</td>
    <td>${escapeHtml(row.action || '-')}</td>
    <td>${escapeHtml(target)}</td>
    <td class="text-cell" title="${escapeHtml(row.remark || '')}">${escapeHtml(row.remark || '-')}</td>
    <td>${created}</td>
  </tr>`;
}

function renderRow(row) {
  const created = row.createTime ? row.createTime.replace('T', ' ') : '-';
  return `
    <tr>
      <td>${escapeHtml(row.withdrawNo || '-')}</td>
      <td title="ID: ${row.userId}">${escapeHtml(row.userNickname || ('用户' + row.userId))}</td>
      <td>${escapeHtml(row.realName || '-')}</td>
      <td title="${escapeHtml(row.accountNo || '')}">${escapeHtml(row.accountNo || '-')}</td>
      <td>${accountText[row.accountType] || '-'}</td>
      <td>${formatMoney(row.amount)}</td>
      <td>${formatMoney(row.fee)}</td>
      <td>${formatMoney(row.actualAmount)}</td>
      <td><span class="status status-${row.status}">${statusText[row.status] || '-'}</span></td>
      <td>${created}</td>
      <td>
        <div class="row-actions">
          <button data-action="1" data-id="${row.id}" ${row.status !== 0 ? 'disabled' : ''}>通过</button>
          <button class="done" data-action="2" data-id="${row.id}" ${row.status !== 1 ? 'disabled' : ''}>完成</button>
          <button class="danger" data-action="3" data-id="${row.id}" ${row.status !== 0 ? 'disabled' : ''}>驳回</button>
        </div>
      </td>
    </tr>
  `;
}

function renderUserRow(row) {
  const created = row.createTime ? row.createTime.replace('T', ' ') : '-';
  const statusClass = row.status === 1 ? 'status-normal' : 'status-banned';
  const actionLabel = row.status === 1 ? '封禁' : '解封';
  const nextStatus = row.status === 1 ? 0 : 1;

  return `
    <tr>
      <td>${row.id}</td>
      <td>${escapeHtml(row.nickname || '-')}</td>
      <td>${escapeHtml(row.phone || '-')}</td>
      <td>${memberText[row.memberLevel] || '-'}</td>
      <td>${row.creditScore ?? '-'}</td>
      <td>${row.violationCount ?? '-'}</td>
      <td><span class="status ${statusClass}">${userStatusText[row.status] || '-'}</span></td>
      <td>${escapeHtml(row.inviteCode || '-')}</td>
      <td>${created}</td>
      <td>
        <div class="row-actions">
          <button data-user-wallet="${row.id}">钱包</button>
          <button data-user-detail="${row.id}">详情</button>
          <button class="${nextStatus === 0 ? 'danger' : 'done'}" data-user-status="${nextStatus}" data-id="${row.id}">${actionLabel}</button>
        </div>
      </td>
    </tr>
  `;
}

function renderAuthRow(row) {
  const updated = (row.updateTime || row.createTime) ? (row.updateTime || row.createTime).replace('T', ' ') : '-';
  const statusClass = row.auditStatus === 1 ? 'status-normal' : row.auditStatus === 2 ? 'status-banned' : 'status-0';
  const canAudit = row.auditStatus === 0;

  return `
    <tr>
      <td>${row.id}</td>
      <td title="ID: ${row.userId}">${escapeHtml(row.nickname || row.phone || ('用户' + row.userId))}</td>
      <td>${authTypeText[row.authType] || row.authTypeText || '-'}</td>
      <td>${escapeHtml(row.realName || '-')}</td>
      <td>${escapeHtml(row.idCard || '-')}</td>
      <td><span class="status ${statusClass}">${authStatusText[row.auditStatus] || row.auditStatusText || '-'}</span></td>
      <td title="${escapeHtml(row.auditRemark || '')}">${escapeHtml(row.auditRemark || '-')}</td>
      <td>${updated}</td>
      <td>
        <div class="row-actions">
          <button data-auth-detail="${row.id}">详情</button>
          <button class="done" data-auth-action="1" data-id="${row.id}" ${canAudit ? '' : 'disabled'}>通过</button>
          <button class="danger" data-auth-action="2" data-id="${row.id}" ${canAudit ? '' : 'disabled'}>驳回</button>
        </div>
      </td>
    </tr>
  `;
}

function renderReportRow(row) {
  const created = row.createTime ? row.createTime.replace('T', ' ') : '-';
  const statusClass = row.status === 1 ? 'status-normal' : row.status === 2 ? 'status-banned' : 'status-0';
  const canAudit = row.status === 0;
  const targetType = reportTargetTypeText[row.targetType] || '对象';

  return `
    <tr>
      <td>${row.id}</td>
      <td>${escapeHtml(targetType)}：${escapeHtml(row.targetTitle || row.targetId || '-')}</td>
      <td title="ID: ${row.reporterId}">${escapeHtml(row.reporterNickname || ('用户' + row.reporterId))}</td>
      <td title="ID: ${row.reportedId}">${escapeHtml(row.reportedNickname || ('用户' + row.reportedId))}</td>
      <td>${reportTypeText[row.type] || row.typeText || '-'}</td>
      <td class="text-cell" title="${escapeHtml(row.content || '')}">${escapeHtml(row.content || '-')}</td>
      <td>${renderReportImages(row)}</td>
      <td><span class="status ${statusClass}">${reportStatusText[row.status] || row.statusText || '-'}</span></td>
      <td class="text-cell" title="${escapeHtml(row.auditRemark || '')}">${escapeHtml(row.auditRemark || '-')}</td>
      <td>${created}</td>
      <td>
        <div class="row-actions">
          <button data-report-detail="${row.id}">详情</button>
          <button class="done" data-report-action="1" data-id="${row.id}" ${canAudit ? '' : 'disabled'}>成立</button>
          <button class="danger" data-report-action="2" data-id="${row.id}" ${canAudit ? '' : 'disabled'}>不成立</button>
        </div>
      </td>
    </tr>
  `;
}

function renderReportImages(row) {
  const images = row.images || [];
  if (!images.length) {
    return '-';
  }
  return `<div class="thumbs">${images.map(url => `
    <button class="thumb-button" type="button" data-image-url="${escapeHtml(url)}">
      <img src="${escapeHtml(url)}" alt="凭证">
    </button>
  `).join('')}</div>`;
}

function renderDemandRow(row) {
  const created = row.createTime ? row.createTime.replace('T', ' ') : '-';
  const statusClass = row.status === 1 ? 'status-normal' : row.status === 0 ? 'status-banned' : 'status-muted';
  const canOffline = row.status === 1;
  const canRestore = row.status === 0;

  return `
    <tr>
      <td>${escapeHtml(row.demandNo || '-')}</td>
      <td title="${escapeHtml(row.title || '-')}">${escapeHtml(row.title || '-')}</td>
      <td title="ID: ${row.userId}">${escapeHtml(row.userNickname || ('用户' + row.userId))}</td>
      <td>${demandTypeText[row.demandType] || '-'}</td>
      <td>${formatMoney(row.rewardAmount)}</td>
      <td>${row.enrollCount ?? 0}/${row.enrollLimit || '不限'}</td>
      <td><span class="status ${statusClass}">${demandStatusText[row.status] || '-'}</span></td>
      <td>${row.viewCount ?? 0}</td>
      <td>${created}</td>
      <td>
        <div class="row-actions">
          <button data-demand-detail="${row.id}">详情</button>
          <button class="danger" data-demand-status="0" data-id="${row.id}" ${canOffline ? '' : 'disabled'}>下架</button>
          <button class="done" data-demand-status="1" data-id="${row.id}" ${canRestore ? '' : 'disabled'}>恢复</button>
        </div>
      </td>
    </tr>
  `;
}

function renderOrderRow(row) {
  const created = row.createTime ? row.createTime.replace('T', ' ') : '-';
  const statusClass = row.status === 3 ? 'status-normal' : row.status === 4 || row.status === 5 || row.status === 6 ? 'status-banned' : 'status-muted';

  return `<tr>
      <td>${escapeHtml(row.orderNo || '-')}</td>
      <td>${orderTypeText[row.orderType] || '-'}</td>
      <td title="ID: ${row.demanderId}">${escapeHtml(row.demanderNickname || ('用户' + row.demanderId))}</td>
      <td title="ID: ${row.providerId}">${escapeHtml(row.providerNickname || ('用户' + row.providerId))}</td>
      <td>${formatMoney(row.amount)}</td>
      <td>${formatMoney(row.commission)}</td>
      <td>${formatMoney(row.providerIncome)}</td>
      <td><span class="status ${statusClass}">${orderStatusText[row.status] || '-'}</span></td>
      <td>${formatCheckPair(row.demanderCheckin, row.providerCheckin)}</td>
      <td>${formatCheckPair(row.demanderCheckout, row.providerCheckout)}</td>
      <td>${created}</td>
      <td><div class="row-actions">
        <button data-order-detail="${row.id}">详情</button>
        ${row.status >= 0 && row.status < 3 ? `<button data-order-violation="${row.id}" class="danger">标记违约</button>` : ''}
      </div></td>
    </tr>`;
}

async function auditWithdraw(id, action) {
  const label = action === 1 ? '通过' : action === 2 ? '完成' : '驳回并退款';
  if (!confirm(`确认${label}该提现申请？`)) {
    return;
  }

  const payload = await request(`/api/admin/withdraw/${id}/audit`, {
    method: 'POST',
    body: JSON.stringify({ action })
  });

  if (payload.code !== 200) {
    alert(payload.msg || '操作失败');
    return;
  }

  await loadWithdraws();
}

async function updateUserStatus(id, status) {
  const label = status === 0 ? '封禁' : '解封';
  if (!confirm(`确认${label}该用户？`)) {
    return;
  }

  const payload = await request(`/api/admin/user/${id}/status`, {
    method: 'POST',
    body: JSON.stringify({ status })
  });

  if (payload.code !== 200) {
    alert(payload.msg || '操作失败');
    return;
  }

  await loadUsers();
}

async function updateDemandStatus(id, status) {
  const label = status === 0 ? '下架' : '恢复';
  if (!confirm(`确认${label}该需求？`)) {
    return;
  }

  const payload = await request(`/api/admin/demand/${id}/status`, {
    method: 'POST',
    body: JSON.stringify({ status })
  });

  if (payload.code !== 200) {
    alert(payload.msg || '操作失败');
    return;
  }

  await loadDemands();
}

async function auditUserAuth(id, status) {
  const label = status === 1 ? '通过' : '驳回';
  let auditRemark = '';
  if (status === 2) {
    auditRemark = prompt('请输入驳回原因', '认证材料不符合要求') || '';
    if (!auditRemark.trim()) {
      return;
    }
  } else if (!confirm('确认通过该认证？')) {
    return;
  }

  const payload = await request(`/api/admin/user-auth/${id}/audit`, {
    method: 'POST',
    body: JSON.stringify({
      status,
      auditRemark: auditRemark.trim() || `${label}认证`
    })
  });

  if (payload.code !== 200) {
    alert(payload.msg || '操作失败');
    return;
  }

  await loadAuths();
}

async function auditReport(id, status) {
  const label = status === 1 ? '成立' : '不成立';
  const defaultRemark = status === 1 ? '举报/申诉成立，已按规则处理' : '材料不足，暂不支持';
  const auditRemark = prompt(`请输入${label}处理备注`, defaultRemark) || '';
  if (!auditRemark.trim()) {
    return;
  }

  const payload = await request(`/api/admin/report/${id}/audit`, {
    method: 'POST',
    body: JSON.stringify({
      status,
      auditRemark: auditRemark.trim()
    })
  });

  if (payload.code !== 200) {
    alert(payload.msg || '操作失败');
    return;
  }

  await loadReports();
}

function formatMoney(value) {
  const number = Number(value || 0);
  if (!isFinite(number)) return '¥0.00';
  return '¥' + number.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function escapeHtml(value) {
  return String(value)
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#039;');
}

/* 侧边栏待办徽章：拉取各审核模块的待处理数量并显示红点（后端真实存在对应列表接口） */
async function refreshSidebarBadges() {
  const targets = [
    { el: document.getElementById('badgeWithdraw'), path: '/api/admin/withdraw/list?status=0&page=1&size=1' },
    { el: document.getElementById('badgeAuth'), path: '/api/admin/user-auth/list?status=0&page=1&size=1' },
    { el: document.getElementById('badgeReport'), path: '/api/admin/report/list?status=0&page=1&size=1' },
    { el: document.getElementById('badgeRefund'), path: '/api/admin/refund/list?status=0&page=1&size=1' },
    { el: document.getElementById('badgeRisk'), path: '/api/admin/risk/list?status=0&page=1&size=1' }
  ];
  for (const t of targets) {
    if (!t.el) continue;
    try {
      const payload = await request(t.path);
      const total = (payload.data && payload.data.total) || 0;
      if (total > 0) {
        t.el.textContent = total > 99 ? '99+' : String(total);
        t.el.style.display = '';
      } else {
        t.el.style.display = 'none';
      }
    } catch (e) {
      // 接口异常（如未登录/网络问题）时不显示徽章，避免误导
      t.el.style.display = 'none';
    }
  }
}

function resetFilters() {
  state.page = 1;
  loadWithdraws();
}

function resetAuthFilters() {
  state.authPage = 1;
  loadAuths();
}

function resetReportFilters() {
  state.reportPage = 1;
  loadReports();
}

function resetUserFilters() {
  state.userPage = 1;
  loadUsers();
}

function resetDemandFilters() {
  state.demandPage = 1;
  loadDemands();
}

function resetOrderFilters() {
  state.orderPage = 1;
  loadOrders();
}

function formatCheckPair(demander, provider) {
  const demanderText = Number(demander) === 1 ? '需已打' : '需未打';
  const providerText = Number(provider) === 1 ? '服已打' : '服未打';
  return `${demanderText} / ${providerText}`;
}

function logout() {
  state.token = '';
  sessionStorage.removeItem(TOKEN_KEY);
  showLogin();
}

loginForm.addEventListener('submit', login);
refreshBtn.addEventListener('click', loadWithdraws);
refreshAuthBtn.addEventListener('click', loadAuths);
refreshReportsBtn.addEventListener('click', loadReports);
refreshUsersBtn.addEventListener('click', loadUsers);
refreshDemandsBtn.addEventListener('click', loadDemands);
refreshOrdersBtn.addEventListener('click', loadOrders);
refreshServicesBtn.addEventListener('click', loadServices);
refreshMomentsBtn.addEventListener('click', loadMoments);
refreshEvaluationsBtn.addEventListener('click', loadEvaluations);
refreshCategoriesBtn.addEventListener('click', loadCategories);
refreshStatsBtn.addEventListener('click', loadStats);
refreshOperationLogsBtn.addEventListener('click', loadOperationLogs);
registerExportHandlers();
logoutBtn.addEventListener('click', logout);
statusFilter.addEventListener('change', resetFilters);
accountTypeFilter.addEventListener('change', resetFilters);
userIdFilter.addEventListener('change', resetFilters);
authStatusFilter.addEventListener('change', resetAuthFilters);
authTypeFilter.addEventListener('change', resetAuthFilters);
authUserIdFilter.addEventListener('change', resetAuthFilters);
reportStatusFilter.addEventListener('change', resetReportFilters);
reportTargetTypeFilter.addEventListener('change', resetReportFilters);
reportTypeFilter.addEventListener('change', resetReportFilters);
reportUserIdFilter.addEventListener('change', resetReportFilters);
userStatusFilter.addEventListener('change', resetUserFilters);
userKeywordFilter.addEventListener('change', resetUserFilters);
demandStatusFilter.addEventListener('change', resetDemandFilters);
demandUserIdFilter.addEventListener('change', resetDemandFilters);
demandKeywordFilter.addEventListener('change', resetDemandFilters);
orderStatusFilter.addEventListener('change', resetOrderFilters);
orderTypeFilter.addEventListener('change', resetOrderFilters);
orderUserIdFilter.addEventListener('change', resetOrderFilters);
orderKeywordFilter.addEventListener('change', resetOrderFilters);

serviceStatusFilter.addEventListener('change', () => { state.servicePage = 1; loadServices(); });
serviceUserIdFilter.addEventListener('change', () => { state.servicePage = 1; loadServices(); });
serviceKeywordFilter.addEventListener('change', () => { state.servicePage = 1; loadServices(); });
momentStatusFilter.addEventListener('change', () => { state.momentPage = 1; loadMoments(); });
momentUserIdFilter.addEventListener('change', () => { state.momentPage = 1; loadMoments(); });
momentKeywordFilter.addEventListener('change', () => { state.momentPage = 1; loadMoments(); });
evalOrderIdFilter.addEventListener('change', () => { state.evalPage = 1; loadEvaluations(); });
evalUserIdFilter.addEventListener('change', () => { state.evalPage = 1; loadEvaluations(); });
categoryTypeFilter.addEventListener('change', loadCategories);
operationLogModuleFilter.addEventListener('change', () => { state.operationLogPage = 1; loadOperationLogs(); });
operationLogActionFilter.addEventListener('change', () => { state.operationLogPage = 1; loadOperationLogs(); });
operationLogAdminFilter.addEventListener('change', () => { state.operationLogPage = 1; loadOperationLogs(); });
categoryForm.addEventListener('submit', saveCategory);
cancelCategoryBtn.addEventListener('click', resetCategoryForm);
bannerForm.addEventListener('submit', saveBanner);
cancelBannerBtn.addEventListener('click', resetBannerForm);
refreshBannersBtn.addEventListener('click', loadBanners);

/* 文本筛选框回车键触发搜索 */
const textFilterBindings = [
  [userIdFilter, resetFilters],
  [authUserIdFilter, resetAuthFilters],
  [reportUserIdFilter, resetReportFilters],
  [userKeywordFilter, resetUserFilters],
  [demandUserIdFilter, resetDemandFilters],
  [demandKeywordFilter, resetDemandFilters],
  [orderUserIdFilter, resetOrderFilters],
  [orderKeywordFilter, resetOrderFilters],
  [serviceUserIdFilter, () => { state.servicePage = 1; loadServices(); }],
  [serviceKeywordFilter, () => { state.servicePage = 1; loadServices(); }],
  [momentUserIdFilter, () => { state.momentPage = 1; loadMoments(); }],
  [momentKeywordFilter, () => { state.momentPage = 1; loadMoments(); }],
  [evalOrderIdFilter, () => { state.evalPage = 1; loadEvaluations(); }],
  [evalUserIdFilter, () => { state.evalPage = 1; loadEvaluations(); }],
  [operationLogModuleFilter, () => { state.operationLogPage = 1; loadOperationLogs(); }],
  [operationLogActionFilter, () => { state.operationLogPage = 1; loadOperationLogs(); }],
  [operationLogAdminFilter, () => { state.operationLogPage = 1; loadOperationLogs(); }],
  [refundOrderNoFilter, () => { state.refundPage = 1; loadRefunds(); }],
  [refundUserIdFilter, () => { state.refundPage = 1; loadRefunds(); }],
  [refundKeywordFilter, () => { state.refundPage = 1; loadRefunds(); }],
  [announcementKeywordFilter, () => { state.announcementPage = 1; loadAnnouncements(); }],
  [riskKeywordFilter, () => { state.riskPage = 1; loadRisks(); }],
  [memberKeywordFilter, () => { state.memberPage = 1; loadMembers(); }]
];
function debounce(fn, wait) {
  let timer;
  return function () {
    clearTimeout(timer);
    timer = setTimeout(fn, wait);
  };
}

textFilterBindings.forEach(([el, fn]) => {
  if (!el) return;
  // 回车即时搜索（兼容原行为）
  el.addEventListener('keydown', (e) => { if (e.key === 'Enter') { e.preventDefault(); fn(); } });
  // 输入即过滤，与下拉筛选行为一致（带防抖，避免逐字符请求）
  el.addEventListener('input', debounce(fn, 400));
});

navItems.forEach(item => {
  item.addEventListener('click', () => switchView(item.dataset.view));
});

/* ========== 侧边栏折叠（按功能分组 + 整栏收起） ========== */
function initSidebar() {
  const adminView = document.getElementById('adminView');
  const toggleBtn = document.getElementById('sidebarToggle');
  if (!adminView) return;

  // 分组标题：点击展开 / 收起该组导航
  document.querySelectorAll('.section-label').forEach(label => {
    const chevron = document.createElement('span');
    chevron.className = 'section-chevron';
    chevron.innerHTML = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><polyline points="6 9 12 15 18 9"/></svg>';
    label.appendChild(chevron);
    label.addEventListener('click', () => {
      label.closest('.sidebar-section').classList.toggle('collapsed');
    });
  });

  // 给导航项补充 title，收起态悬停显示功能名
  navItems.forEach(item => {
    const span = item.querySelector('span:not(.nav-badge)');
    if (span && !item.getAttribute('title')) item.setAttribute('title', span.textContent.trim());
  });

  // 整栏收起 / 展开（状态持久化）
  const applyCollapsed = collapsed => {
    adminView.classList.toggle('sidebar-collapsed', collapsed);
    if (toggleBtn) toggleBtn.setAttribute('aria-expanded', String(!collapsed));
  };
  if (toggleBtn) {
    toggleBtn.addEventListener('click', () => {
      const collapsed = !adminView.classList.contains('sidebar-collapsed');
      applyCollapsed(collapsed);
      try { localStorage.setItem('as_sidebar_collapsed', collapsed ? '1' : '0'); } catch (e) {}
    });
  }
  let saved = '0';
  try { saved = localStorage.getItem('as_sidebar_collapsed') || '0'; } catch (e) {}
  applyCollapsed(saved === '1');
}
initSidebar();

prevPageBtn.addEventListener('click', () => {
  if (state.page > 1) {
    state.page -= 1;
    loadWithdraws();
  }
});

nextPageBtn.addEventListener('click', () => {
  if (state.page < Math.ceil(state.total / state.size)) {
    state.page += 1;
    loadWithdraws();
  }
});

prevAuthPageBtn.addEventListener('click', () => {
  if (state.authPage > 1) {
    state.authPage -= 1;
    loadAuths();
  }
});

nextAuthPageBtn.addEventListener('click', () => {
  if (state.authPage < Math.ceil(state.authTotal / state.authSize)) {
    state.authPage += 1;
    loadAuths();
  }
});

prevReportPageBtn.addEventListener('click', () => {
  if (state.reportPage > 1) {
    state.reportPage -= 1;
    loadReports();
  }
});

nextReportPageBtn.addEventListener('click', () => {
  if (state.reportPage < Math.ceil(state.reportTotal / state.reportSize)) {
    state.reportPage += 1;
    loadReports();
  }
});

prevUserPageBtn.addEventListener('click', () => {
  if (state.userPage > 1) {
    state.userPage -= 1;
    loadUsers();
  }
});

nextUserPageBtn.addEventListener('click', () => {
  if (state.userPage < Math.ceil(state.userTotal / state.userSize)) {
    state.userPage += 1;
    loadUsers();
  }
});

prevDemandPageBtn.addEventListener('click', () => {
  if (state.demandPage > 1) {
    state.demandPage -= 1;
    loadDemands();
  }
});

nextDemandPageBtn.addEventListener('click', () => {
  if (state.demandPage < Math.ceil(state.demandTotal / state.demandSize)) {
    state.demandPage += 1;
    loadDemands();
  }
});

prevOrderPageBtn.addEventListener('click', () => {
  if (state.orderPage > 1) {
    state.orderPage -= 1;
    loadOrders();
  }
});

nextOrderPageBtn.addEventListener('click', () => {
  if (state.orderPage < Math.ceil(state.orderTotal / state.orderSize)) {
    state.orderPage += 1;
    loadOrders();
  }
});

prevServicePageBtn.addEventListener('click', () => {
  if (state.servicePage > 1) { state.servicePage -= 1; loadServices(); }
});
nextServicePageBtn.addEventListener('click', () => {
  if (state.servicePage < Math.ceil(state.serviceTotal / state.serviceSize)) { state.servicePage += 1; loadServices(); }
});
prevMomentPageBtn.addEventListener('click', () => {
  if (state.momentPage > 1) { state.momentPage -= 1; loadMoments(); }
});
nextMomentPageBtn.addEventListener('click', () => {
  if (state.momentPage < Math.ceil(state.momentTotal / state.momentSize)) { state.momentPage += 1; loadMoments(); }
});
prevEvalPageBtn.addEventListener('click', () => {
  if (state.evalPage > 1) { state.evalPage -= 1; loadEvaluations(); }
});
nextEvalPageBtn.addEventListener('click', () => {
  if (state.evalPage < Math.ceil(state.evalTotal / state.evalSize)) { state.evalPage += 1; loadEvaluations(); }
});
prevOperationLogPageBtn.addEventListener('click', () => {
  if (state.operationLogPage > 1) { state.operationLogPage -= 1; loadOperationLogs(); }
});
nextOperationLogPageBtn.addEventListener('click', () => {
  if (state.operationLogPage < Math.ceil(state.operationLogTotal / state.operationLogSize)) { state.operationLogPage += 1; loadOperationLogs(); }
});

withdrawRows.addEventListener('click', (event) => {
  const button = event.target.closest('button[data-action]');
  if (!button) {
    return;
  }
  auditWithdraw(Number(button.dataset.id), Number(button.dataset.action));
});

authRows.addEventListener('click', (event) => {
  const button = event.target.closest('button[data-auth-action]');
  if (!button) {
    return;
  }
  auditUserAuth(Number(button.dataset.id), Number(button.dataset.authAction));
});

reportRows.addEventListener('click', (event) => {
  const imageButton = event.target.closest('button[data-image-url]');
  if (imageButton) {
    window.open(imageButton.dataset.imageUrl, '_blank');
    return;
  }

  const button = event.target.closest('button[data-report-action]');
  if (!button) {
    return;
  }
  auditReport(Number(button.dataset.id), Number(button.dataset.reportAction));
});

userRows.addEventListener('click', (event) => {
  const button = event.target.closest('button[data-user-status]');
  if (!button) {
    return;
  }
  updateUserStatus(Number(button.dataset.id), Number(button.dataset.userStatus));
});

demandRows.addEventListener('click', (event) => {
  const button = event.target.closest('button[data-demand-status]');
  if (!button) {
    return;
  }
  updateDemandStatus(Number(button.dataset.id), Number(button.dataset.demandStatus));
});

serviceRows.addEventListener('click', (event) => {
  const button = event.target.closest('button[data-service-status]');
  if (button) {
    updateServiceItemStatus(Number(button.dataset.id), Number(button.dataset.serviceStatus));
    return;
  }
  const levelButton = event.target.closest('button[data-service-level]');
  if (levelButton) {
    updateServiceItemLevel(Number(levelButton.dataset.id), Number(levelButton.dataset.serviceLevel));
  }
});

momentRows.addEventListener('click', (event) => {
  const imageButton = event.target.closest('button[data-image-url]');
  if (imageButton) {
    window.open(imageButton.dataset.imageUrl, '_blank');
    return;
  }

  const button = event.target.closest('button[data-moment-status]');
  if (!button) return;
  updateMomentStatus(Number(button.dataset.id), Number(button.dataset.momentStatus));
});

evalRows.addEventListener('click', (event) => {
  const button = event.target.closest('button[data-eval-delete]');
  if (!button) return;
  deleteEvaluation(Number(button.dataset.evalDelete));
});

categoryRows.addEventListener('click', (event) => {
  const editBtn = event.target.closest('button[data-category-edit]');
  if (editBtn) {
    try { fillCategoryForm(JSON.parse(editBtn.dataset.categoryEdit)); } catch(e) { alert('解析类别数据失败'); }
    return;
  }
  const delBtn = event.target.closest('button[data-category-delete]');
  if (delBtn) { deleteCategory(Number(delBtn.dataset.categoryDelete)); }
});

bannerRows.addEventListener('click', (event) => {
  const editBtn = event.target.closest('button[data-banner-edit]');
  if (editBtn) {
    try { fillBannerForm(JSON.parse(editBtn.dataset.bannerEdit)); } catch(e) { alert('解析Banner数据失败'); }
    return;
  }
  const delBtn = event.target.closest('button[data-banner-delete]');
  if (delBtn) { deleteBanner(Number(delBtn.dataset.bannerDelete)); return; }
  const toggleBtn = event.target.closest('button[data-banner-toggle]');
  if (toggleBtn) { toggleBannerStatus(Number(toggleBtn.dataset.bannerToggle), Number(toggleBtn.dataset.status)); }
});

/* ========== 详情弹窗 ========== */

function openDetail(title, fields) {
  detailModalTitle.textContent = title;
  let html = '<div class="detail-grid">';
  fields.forEach(f => {
    const cls = f.full ? ' detail-full' : '';
    html += `<div class="detail-item${cls}"><span class="detail-label">${escapeHtml(f.label)}</span><span class="detail-value">${f.html || escapeHtml(String(f.value ?? '-'))}</span></div>`;
  });
  html += '</div>';
  detailModalBody.innerHTML = html;
  detailModal.classList.remove('hidden');
}

function closeModals() {
  passwordModal.classList.add('hidden');
  detailModal.classList.add('hidden');
  walletModal.classList.add('hidden');
}

document.addEventListener('click', (e) => {
  const closeBtn = e.target.closest('[data-close-modal]');
  if (closeBtn) {
    const modal = document.getElementById(closeBtn.dataset.closeModal);
    if (modal) modal.classList.add('hidden');
  }
});

passwordModal.addEventListener('click', (e) => { if (e.target === passwordModal) passwordModal.classList.add('hidden'); });
detailModal.addEventListener('click', (e) => { if (e.target === detailModal) detailModal.classList.add('hidden'); });

async function showDetail(apiPath, title, fieldMap) {
  const payload = await request(apiPath);
  if (payload.code !== 200) { alert(payload.msg || '加载失败'); return; }
  const d = payload.data || {};
  const fields = fieldMap.map(f => ({
    label: f[0],
    value: typeof f[1] === 'function' ? f[1](d) : d[f[1]],
    full: f[2] || false,
    html: typeof f[3] === 'function' ? f[3](d) : undefined
  }));
  openDetail(title, fields);
}

function fmtTime(v) { return v ? String(v).replace('T', ' ') : '-'; }
function fmtMoney(v) { return formatMoney(v); }

/* 用户钱包 + 详情 */
userRows.addEventListener('click', (e) => {
  const wbtn = e.target.closest('[data-user-wallet]');
  if (wbtn) { openWallet(wbtn.dataset.userWallet); return; }
  const btn = e.target.closest('[data-user-detail]');
  if (!btn) return;
  showDetail(`/api/admin/user/${btn.dataset.userDetail}`, '用户详情', [
    ['用户ID', 'id'], ['昵称', 'nickname'], ['手机号', 'phone'],
    ['会员等级', d => memberText[d.memberLevel] || '-'], ['信用分', 'creditScore'],
    ['违约次数', 'violationCount'], ['状态', d => userStatusText[d.status] || '-'],
    ['邀请码', 'inviteCode'], ['注册时间', d => fmtTime(d.createTime)],
    ['头像', 'avatarUrl', true]
  ]);
});

/* ========== 用户钱包 ========== */
const accountTypeText = { 1: '现金', 2: '积分', 3: '冻结' };
const flowTypeText = { 1: '收入', 2: '支出', 3: '冻结', 4: '解冻' };
const bizTypeText = { recharge: '充值', withdraw: '提现', reward: '奖励', commission: '佣金', refund: '退款', penalty: '罚扣' };

async function openWallet(userId) {
  walletState.userId = Number(userId);
  walletState.page = 1;
  walletModalTitle.textContent = '用户钱包 #' + userId;
  const [infoRes, flowRes] = await Promise.all([
    request(`/api/admin/account/info?userId=${userId}`),
    request(`/api/admin/account/flow?userId=${userId}&page=1&size=${walletState.size}`)
  ]);
  if (infoRes.code !== 200) { alert(infoRes.msg || '加载余额失败'); return; }
  renderWalletBalance(infoRes.data || {});
  if (flowRes.code !== 200) { alert(flowRes.msg || '加载流水失败'); return; }
  renderWalletFlow(flowRes.data || {});
  walletModal.classList.remove('hidden');
}

function renderWalletBalance(d) {
  const card = (label, val) => `<div class="summary-card"><span>${label}</span><strong>${formatMoney(val)}</strong></div>`;
  walletBalanceEl.innerHTML = [
    card('现金余额', d.cashBalance),
    card('可用余额', d.availableBalance),
    card('冻结金额', d.frozenAmount),
    card('积分余额', d.pointBalance),
    card('累计收入', d.totalIncome),
    card('累计支出', d.totalExpense)
  ].join('');
}

function renderWalletFlow(pageData) {
  const records = pageData.records || [];
  walletState.total = pageData.total || 0;
  walletPageInfo.textContent = `${walletState.page} / ${Math.max(1, Math.ceil(walletState.total / walletState.size))}`;
  walletPrevBtn.disabled = walletState.page <= 1;
  walletNextBtn.disabled = walletState.page >= Math.ceil(walletState.total / walletState.size);
  walletFlowRows.innerHTML = records.map(renderWalletFlowRow).join('');
  walletFlowEmpty.classList.toggle('hidden', records.length > 0);
}

function renderWalletFlowRow(row) {
  return `<tr>
    <td>${escapeHtml(row.flowNo || '-')}</td>
    <td>${accountTypeText[row.accountType] || row.accountType || '-'}</td>
    <td>${flowTypeText[row.flowType] || row.flowType || '-'}</td>
    <td>${formatMoney(row.amount)}</td>
    <td>${formatMoney(row.balance)}</td>
    <td>${bizTypeText[row.bizType] || escapeHtml(row.bizType || '-')}</td>
    <td>${escapeHtml(row.remark || '-')}</td>
    <td>${fmtTime(row.createTime)}</td>
  </tr>`;
}

async function loadWalletFlow() {
  if (!walletState.userId) return;
  const payload = await request(`/api/admin/account/flow?userId=${walletState.userId}&page=${walletState.page}&size=${walletState.size}`);
  if (payload.code !== 200) { alert(payload.msg || '加载流水失败'); return; }
  renderWalletFlow(payload.data || {});
}

walletPrevBtn.addEventListener('click', () => {
  if (walletState.page > 1) { walletState.page--; loadWalletFlow(); }
});
walletNextBtn.addEventListener('click', () => {
  if (walletState.page < Math.ceil(walletState.total / walletState.size)) { walletState.page++; loadWalletFlow(); }
});
walletModal.addEventListener('click', (e) => { if (e.target === walletModal) walletModal.classList.add('hidden'); });

/* 认证详情 */
authRows.addEventListener('click', (e) => {
  const btn = e.target.closest('[data-auth-detail]');
  if (!btn) return;
  showDetail(`/api/admin/user-auth/${btn.dataset.authDetail}`, '认证详情', [
    ['ID', 'id'], ['用户ID', 'userId'], ['昵称', 'nickname'],
    ['认证类型', d => authTypeText[d.authType] || '-'], ['姓名', 'realName'],
    ['证件号', 'idCard'], ['状态', d => authStatusText[d.auditStatus] || '-'],
    ['审核备注', 'auditRemark', true], ['更新时间', d => fmtTime(d.updateTime || d.createTime)]
  ]);
});

/* 举报/申诉详情 */
reportRows.addEventListener('click', (e) => {
  const btn = e.target.closest('[data-report-detail]');
  if (!btn) return;
  showDetail(`/api/admin/report/${btn.dataset.reportDetail}`, '举报/申诉详情', [
    ['ID', 'id'], ['对象类型', d => reportTargetTypeText[d.targetType] || '-'], ['问题类型', d => reportTypeText[d.type] || '-'],
    ['举报方', d => `${d.reporterId} (${d.reporterNickname || '-'})`],
    ['被举报方', d => `${d.reportedId} (${d.reportedNickname || '-'})`],
    ['状态', d => reportStatusText[d.status] || '-'], ['对象', 'targetTitle'],
    ['举报/申诉内容', 'content', true],
    ['审核备注', 'auditRemark', true],
    ['提交时间', d => fmtTime(d.createTime)]
  ]);
});

/* 需求详情 */
demandRows.addEventListener('click', (e) => {
  const btn = e.target.closest('[data-demand-detail]');
  if (!btn) return;
  showDetail(`/api/admin/demand/${btn.dataset.demandDetail}`, '需求详情', [
    ['需求编号', 'demandNo'], ['标题', 'title', true],
    ['发布人', d => `${d.userNickname || '用户' + d.userId}`], ['类型', d => demandTypeText[d.demandType] || '-'],
    ['悬赏金额', d => fmtMoney(d.rewardAmount)], ['报名人数', 'enrollCount'],
    ['报名上限', 'enrollLimit'], ['状态', d => demandStatusText[d.status] || '-'],
    ['浏览量', 'viewCount'], ['发布时间', d => fmtTime(d.createTime)],
    ['内容描述', 'description', true]
  ]);
});

/* 订单详情 */
orderRows.addEventListener('click', (e) => {
  const btn = e.target.closest('[data-order-detail]');
  if (btn) {
    showDetail(`/api/admin/order/${btn.dataset.orderDetail}`, '订单详情', [
      ['订单编号', 'orderNo'], ['类型', d => orderTypeText[d.orderType] || '-'],
      ['需求方', d => `${d.demanderNickname || '用户' + d.demanderId} (ID:${d.demanderId})`],
      ['服务方', d => `${d.providerNickname || '用户' + d.providerId} (ID:${d.providerId})`],
      ['金额', d => fmtMoney(d.amount)], ['佣金', d => fmtMoney(d.commission)],
      ['服务方收入', d => fmtMoney(d.providerIncome)],
      ['状态', d => orderStatusText[d.status] || '-'],
      ['开始打卡', d => formatCheckPair(d.demanderCheckin, d.providerCheckin)],
      ['结束打卡', d => formatCheckPair(d.demanderCheckout, d.providerCheckout)],
      ['创建时间', d => fmtTime(d.createTime)], ['完成时间', d => fmtTime(d.completeTime)]
    ]);
    return;
  }

  /* 标记违约 */
  const vioBtn = e.target.closest('[data-order-violation]');
  if (vioBtn) {
    const reason = prompt('请输入违约原因（如：未到场、未打卡、虚假信息）：');
    if (reason === null) return;
    if (!reason.trim()) { alert('请输入违约原因'); return; }
    if (!confirm(`确认将该订单标记为违约？\n原因：${reason}\n\n处理规则：\n· 退还需求方订单金额及解锁权益\n· 服务方警告1次，累计3次永久封号`)) return;

    request(`/api/admin/order/${vioBtn.dataset.orderViolation}/violation?reason=${encodeURIComponent(reason)}`, {
      method: 'POST'
    }).then(payload => {
      if (payload.code !== 200) {
        alert(payload.msg || '操作失败');
        return;
      }
      alert('违约标记成功，已执行退款、退还权益、警告服务方');
      loadOrders();
    }).catch(err => alert(err.message || '操作失败'));
  }
});

/* 服务详情 */
serviceRows.addEventListener('click', (e) => {
  const btn = e.target.closest('[data-service-detail]');
  if (!btn) return;
  showDetail(`/api/admin/service/${btn.dataset.serviceDetail}`, '服务详情', [
    ['服务编号', 'serviceNo'], ['标题', 'title', true],
    ['发布人', d => `${d.userNickname || '用户' + d.userId}`], ['价格', d => fmtMoney(d.price)],
    ['状态', d => serviceStatusText[d.status] || '-'],
    ['浏览量', 'viewCount'], ['订单数', 'orderCount'],
    ['评分', 'rating'], ['发布时间', d => fmtTime(d.createTime)],
    ['内容描述', 'description', true]
  ]);
});

/* 动态详情 */
momentRows.addEventListener('click', (e) => {
  const btn = e.target.closest('[data-moment-detail]');
  if (!btn) return;
  showDetail(`/api/admin/moment/${btn.dataset.momentDetail}`, '动态详情', [
    ['动态ID', 'id'], ['发布人', d => `${d.userNickname || '用户' + d.userId} (ID:${d.userId})`],
    ['状态', d => momentStatusText[d.status] || '-'], ['点赞数', 'likeCount'],
    ['评论数', 'commentCount'], ['打赏数', 'rewardCount'],
    ['发布时间', d => fmtTime(d.createTime)],
    ['内容', 'content', true],
    ['图片', d => (d.images || []).join('，'), true],
    ['最新评论', d => (d.comments || []).map(item => `${item.userNickname || '用户' + item.userId}: ${item.content}`).join('\n') || '-', true]
  ]);
});

/* ========== 修改密码 ========== */

changePasswordBtn.addEventListener('click', () => {
  oldPasswordInput.value = '';
  newPasswordInput.value = '';
  confirmPasswordInput.value = '';
  passwordModal.classList.remove('hidden');
});

passwordForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  if (newPasswordInput.value !== confirmPasswordInput.value) {
    alert('两次输入的密码不一致');
    return;
  }
  if (newPasswordInput.value.length < 6) {
    alert('新密码长度不能少于6位');
    return;
  }
  const payload = await request('/api/admin/auth/change-password', {
    method: 'POST',
    body: JSON.stringify({ oldPassword: oldPasswordInput.value, newPassword: newPasswordInput.value })
  });
  if (payload.code !== 200) { alert(payload.msg || '修改失败'); return; }
  if (payload.data && payload.data.token) {
    state.token = payload.data.token;
    sessionStorage.setItem(TOKEN_KEY, state.token);
  }
  alert('密码修改成功');
  passwordModal.classList.add('hidden');
});

/* ========== 管理员管理（仅超级管理员可见可操作） ========== */

function loadManagers() {
  managerRows.innerHTML = '';
  managerEmptyState.classList.add('hidden');
  request('/api/admin/manager/list?page=1&size=100')
    .then(payload => {
      if (payload.code !== 200) { alert(payload.msg || '加载失败'); return; }
      const records = (payload.data && payload.data.records) || [];
      if (!records.length) {
        managerEmptyState.classList.remove('hidden');
        return;
      }
      managerRows.innerHTML = records.map(row => `
        <tr>
          <td>${row.id}</td>
          <td>${escapeHtml(row.username || '')}</td>
          <td>
            <select class="mgr-role" data-id="${row.id}">
              <option value="1" ${row.role === 1 ? 'selected' : ''}>超级管理员</option>
              <option value="2" ${row.role === 2 ? 'selected' : ''}>普通管理员</option>
            </select>
          </td>
          <td>${row.status === 1 ? '启用' : '禁用'}</td>
          <td>${escapeHtml(fmtTime(row.createTime))}</td>
          <td>
            <button class="mgr-toggle" data-id="${row.id}" data-status="${row.status === 1 ? 1 : 0}">${row.status === 1 ? '禁用' : '启用'}</button>
            <button class="mgr-reset" data-id="${row.id}">重置密码</button>
            <button class="mgr-delete danger" data-id="${row.id}">删除</button>
          </td>
        </tr>`).join('');
    })
    .catch(err => console.warn('加载管理员失败:', err.message));
}

addManagerBtn.addEventListener('click', () => {
  managerForm.reset();
  managerFormWrap.classList.toggle('hidden');
});

cancelManagerBtn.addEventListener('click', () => {
  managerFormWrap.classList.add('hidden');
});

managerForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  const username = managerUsername.value.trim();
  const password = managerPassword.value;
  const role = parseInt(managerRole.value, 10);
  if (!username) { alert('账号不能为空'); return; }
  if (password.length < 6) { alert('密码至少6位'); return; }
  const payload = await request(`/api/admin/manager?username=${encodeURIComponent(username)}&password=${encodeURIComponent(password)}&role=${role}`, { method: 'POST' });
  if (payload.code !== 200) { alert(payload.msg || '新增失败'); return; }
  alert('新增成功');
  managerFormWrap.classList.add('hidden');
  loadManagers();
});

managerRows.addEventListener('change', async (e) => {
  const sel = e.target.closest('.mgr-role');
  if (!sel) return;
  const id = sel.dataset.id;
  const role = parseInt(sel.value, 10);
  const payload = await request(`/api/admin/manager/${id}?role=${role}`, { method: 'PUT' });
  if (payload.code !== 200) { alert(payload.msg || '操作失败'); loadManagers(); return; }
  loadManagers();
});

managerRows.addEventListener('click', async (e) => {
  const toggle = e.target.closest('.mgr-toggle');
  const reset = e.target.closest('.mgr-reset');
  const del = e.target.closest('.mgr-delete');
  if (toggle) {
    const id = toggle.dataset.id;
    const newStatus = toggle.dataset.status === '1' ? 0 : 1;
    if (newStatus === 0 && !confirm('确定禁用该管理员？')) { loadManagers(); return; }
    const payload = await request(`/api/admin/manager/${id}?status=${newStatus}`, { method: 'PUT' });
    if (payload.code !== 200) { alert(payload.msg || '操作失败'); return; }
    loadManagers();
  } else if (reset) {
    const id = reset.dataset.id;
    const pwd = prompt('请输入新密码（至少6位）');
    if (!pwd) return;
    if (pwd.length < 6) { alert('密码至少6位'); return; }
    const payload = await request(`/api/admin/manager/${id}/reset-password?newPassword=${encodeURIComponent(pwd)}`, { method: 'POST' });
    if (payload.code !== 200) { alert(payload.msg || '重置失败'); return; }
    alert('密码重置成功');
  } else if (del) {
    const id = del.dataset.id;
    if (!confirm('确定删除该管理员？')) return;
    const payload = await request(`/api/admin/manager/${id}`, { method: 'DELETE' });
    if (payload.code !== 200) { alert(payload.msg || '删除失败'); return; }
    alert('删除成功');
    loadManagers();
  }
});

/* ========== 退款管理（仅超级管理员可见可操作） ========== */

const refundStatusText = { 0: '待审核', 1: '已退款', 2: '已驳回' };

function buildRefundQuery() {
  const params = new URLSearchParams({
    page: String(state.refundPage),
    size: String(state.refundSize)
  });
  if (refundStatusFilter.value) params.set('status', refundStatusFilter.value);
  if (refundOrderNoFilter.value.trim()) params.set('orderNo', refundOrderNoFilter.value.trim());
  if (refundUserIdFilter.value.trim()) params.set('userId', refundUserIdFilter.value.trim());
  if (refundKeywordFilter.value.trim()) params.set('keyword', refundKeywordFilter.value.trim());
  return params.toString();
}

async function loadRefunds() {
  const payload = await request(`/api/admin/refund/list?${buildRefundQuery()}`);
  if (payload.code !== 200) { alert(payload.msg || '加载失败'); return; }
  const pageData = payload.data || {};
  const records = pageData.records || [];
  state.refundTotal = pageData.total || 0;
  refundTotalCount.textContent = String(state.refundTotal);
  refundPageInfo.textContent = `${state.refundPage} / ${Math.max(1, Math.ceil(state.refundTotal / state.refundSize))}`;
  prevRefundPageBtn.disabled = state.refundPage <= 1;
  nextRefundPageBtn.disabled = state.refundPage >= Math.ceil(state.refundTotal / state.refundSize);
  refundRows.innerHTML = records.map(renderRefundRow).join('');
  refundEmptyState.classList.toggle('hidden', records.length > 0);
}

function renderRefundRow(row) {
  const created = row.createTime ? row.createTime.replace('T', ' ') : '-';
  const statusClass = row.status === 0 ? 'status-muted' : row.status === 1 ? 'status-normal' : 'status-banned';
  const canAudit = row.status === 0;
  return `<tr>
      <td>${escapeHtml(row.refundNo || '-')}</td>
      <td>${escapeHtml(row.orderNo || '-')}</td>
      <td title="ID: ${row.userId}">${escapeHtml(row.userNickname || ('用户' + row.userId))}</td>
      <td>${formatMoney(row.refundAmount)}</td>
      <td>${escapeHtml(row.refundReason || '-')}</td>
      <td><span class="status ${statusClass}">${refundStatusText[row.status] || '-'}</span></td>
      <td>${created}</td>
      <td><div class="row-actions">
        <button data-refund-detail="${row.id}">详情</button>
        ${canAudit ? `<button data-refund-approve="${row.id}" class="done">退款</button><button data-refund-reject="${row.id}" class="danger">驳回</button>` : ''}
      </div></td>
    </tr>`;
}

async function auditRefund(id, action) {
  let remark = '';
  if (action === 2) {
    remark = prompt('请输入驳回原因', '退款申请不符合要求') || '';
    if (!remark.trim()) return;
  } else if (!confirm('确认通过该退款申请并执行退款？')) {
    return;
  }
  const payload = await request(`/api/admin/refund/${id}/audit`, {
    method: 'POST',
    body: JSON.stringify({ action, auditRemark: remark.trim() })
  });
  if (payload.code !== 200) { alert(payload.msg || '操作失败'); return; }
  alert(action === 1 ? '退款成功，资金已退回' : '已驳回');
  loadRefunds();
}

addRefundBtn.addEventListener('click', () => {
  refundForm.reset();
  refundFormWrap.classList.toggle('hidden');
});

cancelRefundBtn.addEventListener('click', () => {
  refundFormWrap.classList.add('hidden');
});

refundForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  const orderId = parseInt(refundOrderId.value, 10);
  if (!orderId) { alert('请输入订单ID'); return; }
  const payload = await request('/api/admin/refund/create', {
    method: 'POST',
    body: JSON.stringify({ orderId, refundReason: refundReason.value.trim() })
  });
  if (payload.code !== 200) { alert(payload.msg || '创建失败'); return; }
  alert('退款申请已创建');
  refundFormWrap.classList.add('hidden');
  loadRefunds();
});

refreshRefundsBtn.addEventListener('click', loadRefunds);

prevRefundPageBtn.addEventListener('click', () => {
  if (state.refundPage <= 1) return;
  state.refundPage -= 1;
  loadRefunds();
});

nextRefundPageBtn.addEventListener('click', () => {
  if (state.refundPage >= Math.ceil(state.refundTotal / state.refundSize)) return;
  state.refundPage += 1;
  loadRefunds();
});

refundRows.addEventListener('click', (e) => {
  const detail = e.target.closest('[data-refund-detail]');
  const approve = e.target.closest('[data-refund-approve]');
  const reject = e.target.closest('[data-refund-reject]');
  if (detail) {
    showDetail(`/api/admin/refund/${detail.dataset.refundDetail}`, '退款申请详情', [
      ['退款单号', 'refundNo'],
      ['订单编号', 'orderNo'],
      ['申请人', d => escapeHtml(d.userNickname || ('用户' + d.userId))],
      ['退款金额', d => formatMoney(d.refundAmount)],
      ['退款原因', 'refundReason'],
      ['状态', d => refundStatusText[d.status] || '-'],
      ['处理管理员ID', 'adminId'],
      ['审核备注', 'auditRemark'],
      ['申请时间', d => fmtTime(d.createTime)],
      ['更新时间', d => fmtTime(d.updateTime)]
    ]);
    return;
  }
  if (approve) { auditRefund(approve.dataset.refundApprove, 1); return; }
  if (reject) { auditRefund(reject.dataset.refundReject, 2); return; }
});

[refundStatusFilter, refundOrderNoFilter, refundUserIdFilter, refundKeywordFilter].forEach(el => {
  el.addEventListener('change', () => { state.refundPage = 1; loadRefunds(); });
});

const announcementStatusText = { 0: '草稿', 1: '已发布', 2: '已撤回' };
const announcementCategoryText = { 1: '平台公告', 2: '活动', 3: '维护通知' };
const announcementTargetText = { 1: '全部用户', 2: '需求方', 3: '服务方' };

let announcementRecords = [];

function buildAnnouncementQuery() {
  const params = new URLSearchParams({
    page: String(state.announcementPage),
    size: String(state.announcementSize)
  });
  if (announcementStatusFilter.value) params.set('status', announcementStatusFilter.value);
  if (announcementKeywordFilter.value.trim()) params.set('title', announcementKeywordFilter.value.trim());
  return params.toString();
}

async function loadAnnouncements() {
  const payload = await request(`/api/admin/announcement/list?${buildAnnouncementQuery()}`);
  if (payload.code !== 200) { alert(payload.msg || '加载失败'); return; }
  const pageData = payload.data || {};
  const records = pageData.records || [];
  announcementRecords = records;
  state.announcementTotal = pageData.total || 0;
  announcementTotalCount.textContent = String(state.announcementTotal);
  announcementPageInfo.textContent = `${state.announcementPage} / ${Math.max(1, Math.ceil(state.announcementTotal / state.announcementSize))}`;
  prevAnnouncementPageBtn.disabled = state.announcementPage <= 1;
  nextAnnouncementPageBtn.disabled = state.announcementPage >= Math.ceil(state.announcementTotal / state.announcementSize);
  announcementRows.innerHTML = records.map(renderAnnouncementRow).join('');
  announcementEmptyState.classList.toggle('hidden', records.length > 0);
}

function renderAnnouncementRow(row) {
  const created = row.createTime ? row.createTime.replace('T', ' ') : '-';
  const published = row.publishTime ? row.publishTime.replace('T', ' ') : '-';
  const statusClass = row.status === 0 ? 'status-muted' : row.status === 1 ? 'status-normal' : 'status-banned';
  let actions = '';
  if (row.status === 0) {
    actions = `<button data-ann-edit="${row.id}">编辑</button><button data-ann-publish="${row.id}" class="done">发布</button><button data-ann-delete="${row.id}" class="danger">删除</button>`;
  } else if (row.status === 1) {
    actions = `<button data-ann-offline="${row.id}" class="warn">撤回</button>`;
  } else {
    actions = `<button data-ann-delete="${row.id}" class="danger">删除</button>`;
  }
  return `<tr>
      <td title="${escapeHtml(row.title || '')}">${escapeHtml(row.title || '-')}</td>
      <td>${announcementCategoryText[row.category] || '-'}</td>
      <td>${announcementTargetText[row.target] || '-'}</td>
      <td><span class="status ${statusClass}">${announcementStatusText[row.status] || '-'}</span></td>
      <td>${row.pushCount != null ? row.pushCount : 0}</td>
      <td>${published}</td>
      <td>${created}</td>
      <td><div class="row-actions">${actions}</div></td>
    </tr>`;
}

function collectAnnouncementForm() {
  const title = announcementTitle.value.trim();
  const content = announcementContent.value.trim();
  if (!title) { alert('请填写公告标题'); return null; }
  if (!content) { alert('请填写公告正文'); return null; }
  const category = parseInt(announcementCategory.value, 10);
  const target = parseInt(announcementTarget.value, 10);
  const link = announcementLink.value.trim();
  const id = announcementId.value ? parseInt(announcementId.value, 10) : null;
  return { id, title, content, category, target, link };
}

async function saveAnnouncementDraft() {
  const data = collectAnnouncementForm();
  if (!data) return null;
  const body = JSON.stringify({ title: data.title, content: data.content, category: data.category, target: data.target, link: data.link });
  let payload;
  if (data.id) {
    payload = await request(`/api/admin/announcement/${data.id}`, { method: 'PUT', body });
  } else {
    payload = await request('/api/admin/announcement/create', { method: 'POST', body });
  }
  if (payload.code !== 200) { alert(payload.msg || '保存失败'); return null; }
  return payload.data;
}

addAnnouncementBtn.addEventListener('click', () => {
  announcementForm.reset();
  announcementId.value = '';
  announcementFormTitle.textContent = '新建公告';
  announcementFormWrap.classList.remove('hidden');
});

cancelAnnouncementBtn.addEventListener('click', () => {
  announcementFormWrap.classList.add('hidden');
});

announcementForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  const saved = await saveAnnouncementDraft();
  if (!saved) return;
  alert('已保存草稿');
  announcementFormWrap.classList.add('hidden');
  loadAnnouncements();
});

announcementPublishBtn.addEventListener('click', async () => {
  const data = collectAnnouncementForm();
  if (!data) return;
  const saved = await saveAnnouncementDraft();
  if (!saved) return;
  if (!confirm('确认发布并向目标用户群发该公告？')) return;
  const pub = await request(`/api/admin/announcement/${saved.id}/publish`, { method: 'POST' });
  if (pub.code !== 200) { alert(pub.msg || '发布失败'); return; }
  alert(`公告已发布并群发，送达 ${pub.data.pushCount != null ? pub.data.pushCount : 0} 人`);
  announcementFormWrap.classList.add('hidden');
  loadAnnouncements();
});

function openAnnouncementForm(id) {
  const row = announcementRecords.find(r => r.id === id);
  if (!row) return;
  announcementId.value = String(row.id);
  announcementTitle.value = row.title || '';
  announcementContent.value = row.content || '';
  announcementCategory.value = String(row.category != null ? row.category : 1);
  announcementTarget.value = String(row.target != null ? row.target : 1);
  announcementLink.value = row.link || '';
  announcementFormTitle.textContent = '编辑公告';
  announcementFormWrap.classList.remove('hidden');
}

async function publishAnnouncement(id) {
  if (!confirm('确认发布并向目标用户群发该公告？')) return;
  const payload = await request(`/api/admin/announcement/${id}/publish`, { method: 'POST' });
  if (payload.code !== 200) { alert(payload.msg || '发布失败'); return; }
  alert(`公告已发布并群发，送达 ${payload.data.pushCount != null ? payload.data.pushCount : 0} 人`);
  loadAnnouncements();
}

async function offlineAnnouncement(id) {
  if (!confirm('确认撤回该公告？已送达用户的消息不会撤回。')) return;
  const payload = await request(`/api/admin/announcement/${id}/offline`, { method: 'POST' });
  if (payload.code !== 200) { alert(payload.msg || '操作失败'); return; }
  alert('公告已撤回');
  loadAnnouncements();
}

async function deleteAnnouncement(id) {
  if (!confirm('确认删除该公告？已发布公告需先撤回。')) return;
  const payload = await request(`/api/admin/announcement/${id}`, { method: 'DELETE' });
  if (payload.code !== 200) { alert(payload.msg || '删除失败'); return; }
  alert('公告已删除');
  loadAnnouncements();
}

refreshAnnouncementsBtn.addEventListener('click', loadAnnouncements);

prevAnnouncementPageBtn.addEventListener('click', () => {
  if (state.announcementPage <= 1) return;
  state.announcementPage -= 1;
  loadAnnouncements();
});

nextAnnouncementPageBtn.addEventListener('click', () => {
  if (state.announcementPage >= Math.ceil(state.announcementTotal / state.announcementSize)) return;
  state.announcementPage += 1;
  loadAnnouncements();
});

announcementRows.addEventListener('click', (e) => {
  const edit = e.target.closest('[data-ann-edit]');
  const publish = e.target.closest('[data-ann-publish]');
  const offline = e.target.closest('[data-ann-offline]');
  const del = e.target.closest('[data-ann-delete]');
  if (edit) { openAnnouncementForm(Number(edit.dataset.annEdit)); return; }
  if (publish) { publishAnnouncement(Number(publish.dataset.annPublish)); return; }
  if (offline) { offlineAnnouncement(Number(offline.dataset.annOffline)); return; }
  if (del) { deleteAnnouncement(Number(del.dataset.annDelete)); return; }
});

announcementStatusFilter.addEventListener('change', () => { state.announcementPage = 1; loadAnnouncements(); });

// ============ 风控中心 ============
async function loadRisks() {
  const params = new URLSearchParams({
    page: String(state.riskPage),
    size: String(state.riskSize)
  });
  const status = riskStatusFilter.value;
  const rule = riskRuleFilter.value;
  const level = riskLevelFilter.value;
  const keyword = riskKeywordFilter.value.trim();
  if (status) params.set('status', status);
  if (rule) params.set('ruleCode', rule);
  if (level) params.set('level', level);
  if (keyword) params.set('keyword', keyword);
  const payload = await request(`/api/admin/risk/list?${params.toString()}`);
  const data = payload.data || {};
  const records = data.records || [];
  state.riskTotal = data.total || 0;
  riskTotalCount.textContent = state.riskTotal;
  riskPageInfo.textContent = `${state.riskPage} / ${Math.max(1, Math.ceil(state.riskTotal / state.riskSize))}`;
  riskRows.innerHTML = '';
  if (!records.length) {
    riskEmptyState.classList.remove('hidden');
    return;
  }
  riskEmptyState.classList.add('hidden');
  records.forEach(r => riskRows.appendChild(renderRiskRow(r)));
}

function renderRiskRow(r) {
  const tr = document.createElement('tr');
  const levelText = r.riskLevel === 3 ? '高' : r.riskLevel === 2 ? '中' : '低';
  const levelClass = r.riskLevel === 3 ? 'risk-pill--high' : r.riskLevel === 2 ? 'risk-pill--mid' : 'risk-pill--low';
  const bizText = r.bizType === 1 ? '订单#' + r.bizId : '用户#' + r.bizId;
  const statusText = r.status === 0 ? '待处理' : r.status === 1 ? '已处理' : '已忽略';
  const statusClass = r.status === 0 ? 'risk-pill--pending' : r.status === 1 ? 'risk-pill--done' : 'risk-pill--ignored';
  const handleTime = r.handleTime ? fmtTime(r.handleTime) : '-';
  const createTime = r.createTime ? fmtTime(r.createTime) : '-';
  let actions = `<button type="button" class="mgr-toggle" data-risk-view="${r.id}">详情</button>`;
  if (r.status === 0) {
    actions += ` <button type="button" class="mgr-toggle" data-risk-handle="1" data-risk-id="${r.id}">标记违规</button>`;
    actions += ` <button type="button" class="mgr-delete" data-risk-handle="2" data-risk-id="${r.id}">忽略</button>`;
  }
  tr.innerHTML = `
    <td>${r.id}</td>
    <td>${r.ruleCode}<br><small class="muted">${escapeHtml(r.ruleName)}</small></td>
    <td><span class="risk-pill ${levelClass}">${levelText}</span></td>
    <td>${bizText}</td>
    <td>${r.mainUserId || '-'}</td>
    <td class="risk-evidence">${escapeHtml(r.evidence || '-')}</td>
    <td><span class="risk-pill ${statusClass}">${statusText}</span></td>
    <td>${handleTime}</td>
    <td>${createTime}</td>
    <td>${actions}</td>
  `;
  return tr;
}

function openRiskDetail(title, html) {
  detailModalTitle.textContent = title;
  detailModalBody.innerHTML = html;
  detailModal.classList.remove('hidden');
}

async function viewRisk(id) {
  const payload = await request(`/api/admin/risk/${id}`);
  const r = payload.data;
  if (!r) return;
  const levelText = r.riskLevel === 3 ? '高' : r.riskLevel === 2 ? '中' : '低';
  const statusText = r.status === 0 ? '待处理' : r.status === 1 ? '已处理' : '已忽略';
  const bizText = r.bizType === 1 ? '订单 #' + r.bizId : '用户 #' + r.bizId;
  let html = `
    <div class="detail-grid">
      <div class="detail-item"><span class="detail-label">ID</span><span class="detail-value">${r.id}</span></div>
      <div class="detail-item"><span class="detail-label">规则</span><span class="detail-value">${r.ruleCode}（${escapeHtml(r.ruleName)}）</span></div>
      <div class="detail-item"><span class="detail-label">风险等级</span><span class="detail-value">${levelText}</span></div>
      <div class="detail-item"><span class="detail-label">业务对象</span><span class="detail-value">${bizText}</span></div>
      <div class="detail-item"><span class="detail-label">主责用户</span><span class="detail-value">${r.mainUserId || '-'}</span></div>
      <div class="detail-item"><span class="detail-label">关联用户</span><span class="detail-value">${escapeHtml(r.relatedUserIds || '-')}</span></div>
      <div class="detail-item"><span class="detail-label">状态</span><span class="detail-value">${statusText}</span></div>
      <div class="detail-item"><span class="detail-label">处理管理员</span><span class="detail-value">${r.adminId || '-'}</span></div>
      <div class="detail-item"><span class="detail-label">处理时间</span><span class="detail-value">${r.handleTime ? fmtTime(r.handleTime) : '-'}</span></div>
      <div class="detail-item"><span class="detail-label">创建时间</span><span class="detail-value">${r.createTime ? fmtTime(r.createTime) : '-'}</span></div>
      <div class="detail-item detail-full"><span class="detail-label">证据</span><span class="detail-value">${escapeHtml(r.evidence || '-')}</span></div>
      <div class="detail-item detail-full"><span class="detail-label">处理备注</span><span class="detail-value">${escapeHtml(r.handleRemark || '（无）')}</span></div>
    </div>
  `;
  if (r.status === 0) {
    html += `<div style="display:flex;gap:12px;margin-top:16px">
      <button type="button" class="topbar-btn danger" data-risk-handle="1" data-risk-id="${r.id}">标记违规</button>
      <button type="button" class="topbar-btn" data-risk-handle="2" data-risk-id="${r.id}">忽略</button>
    </div>`;
  }
  openRiskDetail('风控记录 #' + r.id, html);
}

async function handleRisk(id, action) {
  const actionText = action === 1 ? '标记为违规处理' : '忽略该记录';
  const remark = prompt('处理风控记录 #' + id + '：' + actionText + (action === 1 ? '，可填写违规说明' : '，可填写忽略原因') + '（可留空）');
  if (remark === null) return;
  const params = new URLSearchParams({ action: String(action) });
  if (remark.trim()) params.set('remark', remark.trim());
  const payload = await request(`/api/admin/risk/${id}/handle?${params.toString()}`, { method: 'POST' });
  if (payload.code !== 200) { alert(payload.msg || '处理失败'); return; }
  alert('处理成功');
  detailModal.classList.add('hidden');
  loadRisks();
}

async function scanRisk() {
  if (!confirm('确认立即执行风控扫描？将扫描自买自卖与高频接单，新增命中将写入风控记录。')) return;
  const payload = await request('/api/admin/risk/scan', { method: 'POST' });
  if (payload.code !== 200) { alert(payload.msg || '扫描失败'); return; }
  const d = payload.data || {};
  alert(d.message || '扫描完成');
  loadRisks();
}

refreshRiskBtn.addEventListener('click', loadRisks);

scanRiskBtn.addEventListener('click', scanRisk);

prevRiskPageBtn.addEventListener('click', () => {
  if (state.riskPage <= 1) return;
  state.riskPage -= 1;
  loadRisks();
});

nextRiskPageBtn.addEventListener('click', () => {
  if (state.riskPage >= Math.ceil(state.riskTotal / state.riskSize)) return;
  state.riskPage += 1;
  loadRisks();
});

riskRows.addEventListener('click', (e) => {
  const view = e.target.closest('[data-risk-view]');
  const handle = e.target.closest('[data-risk-handle]');
  if (view) { viewRisk(Number(view.dataset.riskView)); return; }
  if (handle) { handleRisk(Number(handle.dataset.riskId), Number(handle.dataset.riskHandle)); }
});

riskStatusFilter.addEventListener('change', () => { state.riskPage = 1; loadRisks(); });
riskRuleFilter.addEventListener('change', () => { state.riskPage = 1; loadRisks(); });
riskLevelFilter.addEventListener('change', () => { state.riskPage = 1; loadRisks(); });

// 详情弹窗内的处置按钮
detailModal.addEventListener('click', (e) => {
  const handle = e.target.closest('[data-risk-handle]');
  if (handle) { handleRisk(Number(handle.dataset.riskId), Number(handle.dataset.riskHandle)); }
});

/* ========== 会员管理 ========== */

function loadMembers() {
  const params = new URLSearchParams({ page: String(state.memberPage), size: String(state.memberSize) });
  if (memberLevelFilter.value !== '') params.set('level', memberLevelFilter.value);
  if (memberKeywordFilter.value.trim()) params.set('keyword', memberKeywordFilter.value.trim());

  request(`/api/admin/member/list?${params.toString()}`)
    .then(payload => {
      if (payload.code !== 200) { alert(payload.msg || '加载失败'); return; }
      const data = payload.data || {};
      const list = data.records || [];
      state.memberTotal = data.total || 0;
      memberTotalCount.textContent = state.memberTotal;
      const totalPages = Math.max(1, Math.ceil(state.memberTotal / state.memberSize));
      memberPageInfo.textContent = `${state.memberPage} / ${totalPages}`;
      if (!list.length) {
        memberRows.innerHTML = '';
        if (memberEmptyState) memberEmptyState.classList.remove('hidden');
        return;
      }
      if (memberEmptyState) memberEmptyState.classList.add('hidden');
      memberRows.innerHTML = list.map(renderMemberRow).join('');
    })
    .catch(err => alert(err.message || '加载失败'));
}

function renderMemberRow(m) {
  const isSuper = state.role === 1;
  const expireText = m.permanent ? '永久' : (m.memberExpire ? fmtTime(m.memberExpire) : '-');
  const actions = isSuper
    ? `<button class="row-btn" data-act="level" data-id="${m.id}">调整等级</button>
       <button class="row-btn" data-act="rights" data-id="${m.id}">调整权益</button>
       <button class="row-btn ghost" data-act="detail" data-id="${m.id}">详情</button>`
    : `<button class="row-btn ghost" data-act="detail" data-id="${m.id}">详情</button>`;
  return `<tr>
    <td>${m.id}</td>
    <td>${escapeHtml(m.nickname || '-')}</td>
    <td>${escapeHtml(m.phone || '-')}</td>
    <td>${memberText[m.memberLevel] || m.memberLevel || '-'}</td>
    <td>${expireText}</td>
    <td>${m.browseCount ?? 0}</td>
    <td>${m.unlockCount ?? 0}</td>
    <td>${m.generalCount ?? 0}</td>
    <td>${m.topCount ?? 0}</td>
    <td class="row-actions">${actions}</td>
  </tr>`;
}

memberRows.addEventListener('click', (e) => {
  const btn = e.target.closest('[data-act]');
  if (!btn) return;
  const id = btn.dataset.id;
  const act = btn.dataset.act;
  if (act === 'detail') viewMember(id);
  else if (act === 'level') openMemberLevel(id);
  else if (act === 'rights') openMemberRights(id);
});

function viewMember(id) {
  showDetail(`/api/admin/member/${id}`, '会员详情', [
    ['用户ID', 'id'],
    ['昵称', 'nickname'],
    ['手机号', 'phone'],
    ['会员等级', d => memberText[d.memberLevel] || d.memberLevel],
    ['有效期', d => d.permanent ? '永久' : (d.memberExpire ? fmtTime(d.memberExpire) : '-')],
    ['用户状态', d => d.status === 1 ? '正常' : d.status === 0 ? '封禁' : (d.status ?? '-')],
    ['浏览次数', 'browseCount'],
    ['解锁次数', 'unlockCount'],
    ['通用权益', 'generalCount'],
    ['置顶次数', 'topCount']
  ]);
}

function openMemberLevel(id) {
  memberLevelUserId.value = id;
  memberLevelSelect.value = '1';
  memberLevelMonths.value = '1';
  memberLevelReason.value = '';
  memberLevelModal.classList.remove('hidden');
}

memberLevelForm.addEventListener('submit', (e) => {
  e.preventDefault();
  const id = memberLevelUserId.value;
  const level = parseInt(memberLevelSelect.value, 10);
  const months = parseInt(memberLevelMonths.value, 10) || 1;
  const reason = memberLevelReason.value.trim();
  const params = new URLSearchParams({ level: String(level), months: String(months) });
  if (reason) params.set('reason', reason);
  request(`/api/admin/member/${id}/level?${params.toString()}`, { method: 'POST' })
    .then(payload => {
      if (payload.code !== 200) { alert(payload.msg || '调整失败'); return; }
      alert('会员等级调整成功');
      memberLevelModal.classList.add('hidden');
      loadMembers();
    })
    .catch(err => alert(err.message || '调整失败'));
});

function openMemberRights(id) {
  memberRightsUserId.value = id;
  memberRightsBrowse.value = '0';
  memberRightsUnlock.value = '0';
  memberRightsGeneral.value = '0';
  memberRightsTop.value = '0';
  memberRightsReason.value = '';
  memberRightsModal.classList.remove('hidden');
}

memberRightsForm.addEventListener('submit', (e) => {
  e.preventDefault();
  const id = memberRightsUserId.value;
  const dto = {
    browseDelta: parseInt(memberRightsBrowse.value, 10) || 0,
    unlockDelta: parseInt(memberRightsUnlock.value, 10) || 0,
    generalDelta: parseInt(memberRightsGeneral.value, 10) || 0,
    topDelta: parseInt(memberRightsTop.value, 10) || 0,
    reason: memberRightsReason.value.trim()
  };
  if (dto.browseDelta === 0 && dto.unlockDelta === 0 && dto.generalDelta === 0 && dto.topDelta === 0) {
    alert('请至少填写一项权益变动');
    return;
  }
  request(`/api/admin/member/${id}/rights`, { method: 'POST', body: JSON.stringify(dto) })
    .then(payload => {
      if (payload.code !== 200) { alert(payload.msg || '调整失败'); return; }
      alert('会员权益调整成功');
      memberRightsModal.classList.add('hidden');
      loadMembers();
    })
    .catch(err => alert(err.message || '调整失败'));
});

memberLevelFilter.addEventListener('change', () => { state.memberPage = 1; loadMembers(); });
refreshMembersBtn.addEventListener('click', () => loadMembers());
prevMemberPageBtn.addEventListener('click', () => {
  if (state.memberPage > 1) { state.memberPage -= 1; loadMembers(); }
});
nextMemberPageBtn.addEventListener('click', () => {
  const totalPages = Math.max(1, Math.ceil(state.memberTotal / state.memberSize));
  if (state.memberPage < totalPages) { state.memberPage += 1; loadMembers(); }
});

/* 趋势天数切换 */
if (trendDaysSelect) {
  trendDaysSelect.addEventListener('change', () => loadStats());
}

if (state.token) {
  const savedRole = sessionStorage.getItem('anyskills_admin_role');
  if (savedRole) state.role = parseInt(savedRole, 10);
  const savedName = sessionStorage.getItem('anyskills_admin_name');
  if (savedName) state.adminName = savedName;
  applyRoleVisibility();
  ensureVisibleView();
  updateAdminMeta();
  showAdmin();
  loadCurrentView().catch(err => {
    // 仅 401 时退出登录，其他错误（网络异常、后端重启等）保留登录状态
    if (err.message && (err.message.includes('登录已失效') || err.message.includes('401'))) {
      logout();
    } else {
      console.warn('页面加载失败，保留登录状态:', err.message);
    }
  });
} else {
  showLogin();
}
