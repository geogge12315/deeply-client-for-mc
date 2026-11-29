/* Deeply Client 官网 — 所有页面共用脚本 */
(function () {
  'use strict';

  // 年份
  const year = document.getElementById('year');
  if (year) year.textContent = new Date().getFullYear();

  // 移动端菜单
  const toggle = document.getElementById('menuToggle');
  const links = document.getElementById('navLinks');
  if (toggle && links) {
    toggle.addEventListener('click', () => links.classList.toggle('open'));
    links.querySelectorAll('a').forEach(a => a.addEventListener('click', () => links.classList.remove('open')));
  }

  // 滚动淡入
  const io = new IntersectionObserver(entries => {
    entries.forEach(e => {
      if (e.isIntersecting) {
        e.target.classList.add('visible');
        io.unobserve(e.target);
      }
    });
  }, { threshold: 0.12 });
  document.querySelectorAll('.reveal').forEach(el => io.observe(el));

  // Mod 库列表（mods.html 使用）
  window.loadMods = async function () {
    const box = document.getElementById('modList');
    if (!box) return;
    try {
      const data = await (await fetch('/api/files')).json();
      const files = data.files || [];
      if (!files.length) {
        box.innerHTML = '<div class="mod-empty">还没有 Mod，登录后台上传第一个吧。</div>';
        return;
      }
      box.innerHTML = '<table><thead><tr><th>文件名</th><th>大小</th><th>上传时间</th><th>操作</th></tr></thead><tbody>' +
        files.map(f => {
          const size = f.size < 1048576 ? (f.size / 1024).toFixed(1) + ' KB' : (f.size / 1048576).toFixed(1) + ' MB';
          return `<tr><td>${f.name}</td><td>${size}</td><td>${new Date(f.mtime).toLocaleString('zh-CN')}</td><td><a href="${f.url}" download>下载 ↓</a></td></tr>`;
        }).join('') + '</tbody></table>';
    } catch (e) {
      box.innerHTML = '<div class="mod-empty">Mod 库暂时不可用</div>';
    }
  };
  if (document.getElementById('modList')) window.loadMods();
})();
