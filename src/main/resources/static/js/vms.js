/* vms 公共脚本：请求封装、表单弹窗、导入导出等。依赖 Layui（layer 组件由调用方传入）。 */
(function () {
  'use strict';
  var VMS = window.VMS = {};

  /** 请求 /api/**：响应 code 为 0 时 resolve 整个 json，否则 reject(Error)。 */
  VMS.req = function (url, options) {
    options = options || {};
    var init = { method: options.method || 'GET', headers: {}, credentials: 'same-origin' };
    if (options.body instanceof FormData) {
      init.body = options.body;
    } else if (options.body !== undefined && options.body !== null) {
      init.headers['Content-Type'] = 'application/json';
      init.body = JSON.stringify(options.body);
    }
    return fetch(url, init).then(function (res) {
      if (res.status === 401) {
        top.location.href = '/login';
        return new Promise(function () {});
      }
      if (res.status === 403) {
        throw new Error('没有访问权限');
      }
      var type = res.headers.get('content-type') || '';
      if (type.indexOf('json') === -1) {
        throw new Error('服务器返回异常（HTTP ' + res.status + '）');
      }
      return res.json();
    }).then(function (json) {
      if (!json || json.code !== 0) {
        throw new Error((json && json.msg) || '操作失败');
      }
      return json;
    });
  };

  /** 表单值转数字；空值返回 null。 */
  VMS.num = function (value) {
    if (value === undefined || value === null || String(value).trim() === '') return null;
    return Number(String(value).trim());
  };

  VMS.numText = function (value, digits) {
    return value === null || value === undefined ? '' : Number(value).toFixed(digits);
  };

  VMS.query = function (params) {
    return Object.keys(params)
      .filter(function (k) { return params[k] !== null && params[k] !== undefined && params[k] !== ''; })
      .map(function (k) { return encodeURIComponent(k) + '=' + encodeURIComponent(params[k]); })
      .join('&');
  };

  /** 读取容器内所有带 name 的表单控件。 */
  VMS.values = function (root) {
    var out = {};
    Array.prototype.forEach.call(root.querySelectorAll('input[name], select[name], textarea[name]'), function (el) {
      if (el.type === 'checkbox') out[el.name] = el.checked ? el.value : '';
      else out[el.name] = el.type === 'password' ? el.value : el.value.trim();
    });
    return out;
  };

  /** 填充表单。 */
  VMS.fill = function (root, data) {
    Object.keys(data).forEach(function (key) {
      var el = root.querySelector('[name="' + key + '"]');
      if (!el) return;
      el.value = data[key] === null || data[key] === undefined ? '' : data[key];
    });
  };

  /** 带 data-required 的控件不能为空；返回错误信息或 null。 */
  VMS.checkRequired = function (root) {
    var els = root.querySelectorAll('[data-required]');
    for (var i = 0; i < els.length; i++) {
      if (!els[i].value.trim()) {
        els[i].focus();
        return (els[i].getAttribute('placeholder') || '必填项') + '不能为空';
      }
    }
    return null;
  };

  VMS.download = function (url) {
    var a = document.createElement('a');
    a.href = url;
    a.style.display = 'none';
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
  };

  /**
   * 用页面里 id="form-tpl" 的模板弹出表单窗口。
   * opts: { title, values, width, afterOpen(root), onSubmit(values) -> Promise }
   */
  VMS.openForm = function (layer, opts) {
    var narrow = window.innerWidth < 768;
    layer.open({
      type: 1,
      title: opts.title,
      content: document.getElementById('form-tpl').innerHTML,
      shadeClose: false,
      maxmin: !narrow,
      area: narrow ? ['100%', '100%'] : [opts.width || '560px'],
      success: function (layero) {
        var root = layero[0];
        root.querySelector('.vms-cancel').addEventListener('click', function () {
          layer.close(layero);
        });
        root.querySelector('.vms-submit').addEventListener('click', function () {
          var message = VMS.checkRequired(root);
          if (message) {
            layer.msg(message, { icon: 2 });
            return;
          }
          var button = this;
          button.disabled = true;
          Promise.resolve(opts.onSubmit(VMS.values(root))).then(function () {
            layer.close(layero);
          }, function (e) {
            button.disabled = false;
            layer.msg(e.message || '操作失败', { icon: 2, time: 2500 });
          });
        });
        if (opts.values) {
          VMS.fill(root, opts.values);
        }
        if (opts.afterOpen) {
          opts.afterOpen(root);
        }
      }
    });
  };

  /** 确认框；onOk 返回 Promise。 */
  VMS.confirm = function (layer, text, onOk) {
    layer.confirm(text, { icon: 3, title: '请确认' }, function (index) {
      layer.close(index);
      Promise.resolve(onOk()).catch(function (e) {
        layer.msg(e.message || '操作失败', { icon: 2, time: 2500 });
      });
    });
  };

  /** 输入框；onOk(value) 返回 Promise。 */
  VMS.prompt = function (layer, opts) {
    layer.prompt({
      title: opts.title,
      formType: opts.formType || 0,
      value: opts.value || '',
      placeholder: opts.placeholder || '',
      maxlength: opts.maxlength || 40
    }, function (value, index) {
      layer.close(index);
      Promise.resolve(opts.onOk(value)).catch(function (e) {
        layer.msg(e.message || '操作失败', { icon: 2, time: 2500 });
      });
    });
  };

  /** 选择 Excel 文件并上传；onDone 在导入成功后调用。 */
  VMS.pickExcel = function (layer, url, onDone) {
    var input = document.createElement('input');
    input.type = 'file';
    input.accept = '.xlsx,.xls';
    input.addEventListener('change', function () {
      var file = input.files[0];
      if (!file) return;
      var data = new FormData();
      data.append('file', file);
      var loading = layer.load();
      VMS.req(url, { method: 'POST', body: data }).then(function (json) {
        layer.close(loading);
        var summary = json.data;
        var detail = summary.errors && summary.errors.length ? '<br><br>' + summary.errors.join('<br>') : '';
        layer.alert('共 ' + summary.total + ' 行，成功 ' + summary.success + ' 行，失败 ' + summary.failed + ' 行' + detail,
          { icon: summary.failed ? 0 : 1, title: '导入结果' });
        if (onDone) onDone();
      }, function (e) {
        layer.close(loading);
        layer.msg(e.message, { icon: 2, time: 2500 });
      });
    });
    input.click();
  };

  /** 绑定回车搜索。 */
  VMS.enter = function (elements, handler) {
    elements.forEach(function (el) {
      el.addEventListener('keydown', function (e) {
        if (e.key === 'Enter') handler();
      });
    });
  };
})();
