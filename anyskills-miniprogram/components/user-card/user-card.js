Component({
  options: { addGlobalClass: true },
  properties: {
    item: {
      type: Object,
      value: {}
    }
  },

  methods: {
    onTap() {
      const { id } = this.data.item;
      this.triggerEvent('itemtap', { id });
    }
  }
});
