Component({
  options: { addGlobalClass: true },
  properties: {
    item: {
      type: Object,
      value: {}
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
