const request = require('../../utils/request.js')
const { formatTimeFull } = require('../../utils/common.js')

Page({
  data: {
    id: '',
    flow: {},
    loading: true
  },

  onLoad(options) {
    const id = options.id || ''
    this.setData({ id })
    if (id) {
      this.loadDetail(id)
    }
  },

  loadDetail(id) {
    wx.showLoading({ title: '加载中...' })
    request.get(`/api/account/flow/${id}`)
      .then(flow => {
        this.setData({
          flow: normalizeFlow(flow),
          loading: false
        })
      })
      .catch(() => {
        this.setData({ loading: false })
      })
      .finally(() => wx.hideLoading())
  }
})

function normalizeFlow(flow) {
  const accountTypeMap = {
    1: '现金账户',
    2: '积分账户',
    3: '冻结账户'
  }
  const flowTypeMap = {
    1: '收入',
    2: '支出',
    3: '冻结',
    4: '解冻'
  }
  const bizTypeMap = {
    recharge: '充值',
    withdraw: '提现',
    reward: '奖励',
    commission: '佣金',
    refund: '退款',
    penalty: '扣罚',
    member_open: '会员开通',
    demand_order: '需求订单',
    service_order: '服务订单',
    demand_order_cancel: '需求订单取消',
    service_order_cancel: '服务订单取消',
    demand_order_settle: '需求订单结算',
    service_order_settle: '服务订单结算',
    order_income: '订单收入',
    interview_reward: '面试福利'
  }

  const amount = Number(flow.amount || 0)
  const sign = flow.flowType === 1 || flow.flowType === 4 ? '+' : '-'
  return {
    ...flow,
    accountTypeText: accountTypeMap[flow.accountType] || '未知账户',
    flowTypeText: flowTypeMap[flow.flowType] || '未知类型',
    bizTypeText: bizTypeMap[flow.bizType] || flow.bizType || '其他',
    amountText: `${sign}${Math.round(amount)}`,
    balanceText: Math.round(Number(flow.balance || 0)),
    createTimeText: formatTimeFull(flow.createTime),
    amountClass: sign === '+' ? 'income' : 'expense'
  }
}
