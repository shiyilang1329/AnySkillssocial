Component({
  options: { addGlobalClass: true },
  properties: {
    item: {
      type: Object,
      value: {}
    },
    showDistance: {
      type: Boolean,
      value: false
    },
    flush: {
      type: Boolean,
      value: false
    }
  },

  methods: {
    onTap() {
      const { id } = this.data.item;
      this.triggerEvent('itemtap', { id });
    }
  }
});
