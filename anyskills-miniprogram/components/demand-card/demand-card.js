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
    }
  },

  methods: {
    onTap() {
      const { id } = this.data.item;
      this.triggerEvent('tap', { id });
    }
  }
});
