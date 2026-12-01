
    (function () {
      const slides = Array.from(document.querySelectorAll('.slide'));
      const total = slides.length;
      let idx = 0;

      const counter = document.getElementById('slideCounter');
      const progress = document.getElementById('progressFill');
      const overview = document.getElementById('overview');
      const overviewGrid = document.getElementById('overviewGrid');
      const btnOverview = document.getElementById('btnOverview');
      const lightbox = document.getElementById('lightbox');
      const lightboxImg = document.getElementById('lightboxImg');
      const lightboxCap = document.getElementById('lightboxCap');

      const pad = (n) => String(n).padStart(2, '0');

      /* ── Pila de 4 bloques: cada bloque agrupa las slides de un tema ── */
      const BLOCKS = [
        { kicker: 'Rubén',  num: '1–8',   title: 'Del contexto a las clases',  sub: 'Portada, contexto y Diagrama de Clases (I–VI)',      c: '#7c3aed', d: '#4c1d95', from: 0,  to: 7 },
        { kicker: 'Tania',  num: '9–10',  title: 'La memoria de datos',        sub: 'Modelo ER: 43 tablas, decisiones y trazabilidad',    c: '#047857', d: '#064e3b', from: 8,  to: 9 },
        { kicker: 'Sasha',  num: '11–14', title: 'El comportamiento dinámico', sub: 'Diagramas de Secuencia (I–IV)',                      c: '#c2410c', d: '#7c2d12', from: 10, to: 13 },
        { kicker: 'Julio',  num: '15–24', title: 'De la arquitectura a la entrega', sub: 'Artefactos, Patrones y Cierre (Entrega 3)',     c: '#a21caf', d: '#581c87', from: 14, to: 23 }
      ];
      BLOCKS.forEach(b => { b.idx = []; });
      const blockOf = slides.map((s, i) => {
        let kk = BLOCKS.findIndex(b => i >= b.from && i <= b.to);
        if (kk < 0) kk = BLOCKS.length - 1;
        BLOCKS[kk].idx.push(i);
        return kk;
      });

      const tower = document.createElement('aside');
      tower.className = 'tower';
      tower.id = 'tower';
      tower.setAttribute('aria-label', 'Pila de presentadores');
      document.body.appendChild(tower);

      const slabs = BLOCKS.map((b, k) => {
        const el = document.createElement('div');
        el.className = 'slab';
        el.style.setProperty('--c', b.c);
        el.style.setProperty('--d', b.d);
        el.innerHTML = `
          <div class="st-kicker">${b.kicker}</div>
          <div class="st-num">${b.num}</div>
          <div class="st-title">${b.title}</div>
          <div class="st-sub">${b.sub}</div>
          <div class="st-now"></div>
          <div class="st-foot">
            <div class="st-dots">${b.idx.map(() => '<i></i>').join('')}</div>
            <span class="st-count"></span>
          </div>`;
        el.addEventListener('click', () => go(b.idx[0]));
        tower.appendChild(el);
        return el;
      });

      function updateTower() {
        const k = blockOf[idx];
        slabs.forEach((el, j) => {
          el.classList.toggle('gone', j < k);
          el.style.setProperty('--depth', Math.max(0, j - k));
          if (j !== k) return;
          const b = BLOCKS[j];
          const pos = b.idx.indexOf(idx);
          el.querySelector('.st-count').textContent = `${pos + 1}/${b.idx.length}`;
          el.querySelector('.st-now').textContent = slides[idx].dataset.title || '';
          el.querySelectorAll('.st-dots i').forEach((dot, di) => {
            dot.classList.toggle('done', di < pos);
            dot.classList.toggle('cur', di === pos);
          });
        });
      }

      function renderOverview() {
        overviewGrid.innerHTML = '';
        slides.forEach((s, i) => {
          const el = document.createElement('div');
          el.className = 'ov-card' + (i === idx ? ' current' : '');
          el.innerHTML = `
            <span class="label">${pad(i + 1)} · ${s.dataset.block || ''}</span>
            <div style="font-weight:700; font-size:13.5px; line-height:1.35;">${s.dataset.title || ''}</div>
          `;
          el.addEventListener('click', () => { go(i); toggleOverview(false); });
          overviewGrid.appendChild(el);
        });
      }

      function toggleOverview(force) {
        const open = typeof force === 'boolean' ? force : !overview.classList.contains('open');
        if (open) renderOverview();
        overview.classList.toggle('open', open);
        btnOverview.classList.toggle('active', open);
      }

      /* ── Pasos (build) dentro de una slide ── */
      let revealed = 0;
      let stepItems = [];

      function stepsActive() {
        if (!stepItems.length) return false;
        const panel = stepItems[0].closest('.seg-panel');
        return !panel || panel.classList.contains('active');
      }

      function initSteps(slide, showAll) {
        const sel = slide.dataset.steps;
        stepItems = sel ? Array.from(slide.querySelectorAll(sel)) : [];
        revealed = showAll ? stepItems.length : 0;
        stepItems.forEach((el, i) => {
          el.classList.add('step-item');
          el.classList.toggle('pending', i >= revealed);
        });
        const start = showAll ? 0 : (parseInt(slide.dataset.stepsStart, 10) || 0);
        if (start > 0) {
          setTimeout(() => {
            if (slides[idx] !== slide) return;
            for (let k = 0; k < start; k++) stepForward();
          }, 120);
        }
      }

      function stepForward() {
        if (!stepsActive() || revealed >= stepItems.length) return false;
        stepItems[revealed].classList.remove('pending');
        revealed++;
        return true;
      }

      function stepBack() {
        if (!stepsActive() || revealed <= 0) return false;
        revealed--;
        stepItems[revealed].classList.add('pending');
        return true;
      }

      function advance() { if (!stepForward()) go(idx + 1); }
      function retreat() { if (!stepBack()) go(idx - 1, true); }

      function go(next, fromBack) {
        next = Math.max(0, Math.min(total - 1, next));
        if (idx === 1 && next !== 1) document.dispatchEvent(new Event('slide2-exit'));
        slides[idx].classList.remove('active');
        idx = next;
        const s = slides[idx];
        s.classList.add('active');
        s.scrollTop = 0;
        initSteps(s, !!fromBack);
        document.body.classList.toggle('tower-on', idx >= 1);
        updateTower();
        if (idx === 1) document.dispatchEvent(new Event('slide2-enter'));

        counter.textContent = `${pad(idx + 1)} / ${pad(total)}`;
        progress.style.width = `${((idx + 1) / total) * 100}%`;

        if (overview.classList.contains('open')) renderOverview();
      }

      document.querySelectorAll('.seg-bar').forEach(bar => {
        bar.querySelectorAll('.seg-btn').forEach(btn => {
          btn.addEventListener('click', () => {
            const slide = btn.closest('.slide');
            bar.querySelectorAll('.seg-btn').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            slide.querySelectorAll('.seg-panel').forEach(p => {
              p.classList.toggle('active', p.id === btn.dataset.target);
            });
            slide.querySelectorAll('[data-for]').forEach(el => {
              el.classList.toggle('is-on', el.dataset.for === btn.dataset.target);
            });
          });
        });
      });

      /* ── Slide 2: pila navegable + temporizador de lectura ── */
      (function setupSlide2Guide() {
        const panel = document.getElementById('s2-a');
        if (!panel) return;
        const originalGrid = panel.querySelector('.grid-2');
        if (!originalGrid) return;
        const cards = Array.from(originalGrid.querySelectorAll(':scope > .panel'));
        if (!cards.length) return;
        const labels = cards.map(card => card.querySelector('h3')?.textContent?.trim() || 'Bloque');
        const wrap = document.createElement('div'); wrap.className = 's2-walkthrough';
        const stack = document.createElement('aside'); stack.className = 's2-stack';
        stack.innerHTML = '<p class="s2-stack-heading">Pila de lectura · 4 bloques</p>';
        const stage = document.createElement('div'); stage.className = 's2-stage';
        const controls = document.createElement('div'); controls.className = 's2-controls';
        controls.innerHTML = `
          <div class="s2-controls-right">
            <button type="button" class="s2-control-btn" id="s2Prev">← Anterior</button>
            <button type="button" class="s2-control-btn primary" id="s2Pause">Pausar</button>
            <button type="button" class="s2-control-btn" id="s2Next">Siguiente →</button>
          </div>`;
        const host = document.createElement('div'); host.className = 's2-card-host'; host.id = 's2CardHost';
        originalGrid.replaceWith(wrap); wrap.append(stack, stage); stage.append(host, controls);

        cards.forEach((card, i) => {
          const button = document.createElement('button'); button.type = 'button';
          button.className = 's2-stack-item'; button.innerHTML = `<span class="s2-stack-num">0${i+1}</span><span>${labels[i]}</span>`;
          button.addEventListener('click', () => showCard(i, true)); stack.append(button);
          card.classList.remove('step-item','pending'); host.appendChild(card);
        });
        const duration = 60_000;
        let current = 0, remaining = duration, deadline = 0, running = false, interval = null;
        const pauseBtn = controls.querySelector('#s2Pause');
        const prevBtn = controls.querySelector('#s2Prev');
        const nextBtn = controls.querySelector('#s2Next');
        const timer = document.createElement('div');
        timer.className = 's2-mini-timer';
        timer.setAttribute('aria-live', 'off');
        stage.appendChild(timer);
        function formatTime(ms) {
          const sec = Math.max(0, Math.ceil(ms / 1000));
          return `${Math.floor(sec / 60)}:${String(sec % 60).padStart(2, '0')}`;
        }
        function paint() {
          timer.textContent = formatTime(remaining);
          pauseBtn.textContent = running ? 'Pausar' : 'Reanudar';
          prevBtn.disabled = current === 0;
          nextBtn.textContent = current === cards.length-1 ? 'Volver al inicio ↻' : 'Siguiente →';
          stack.querySelectorAll('.s2-stack-item').forEach((b,i) => {
            b.classList.toggle('active', i===current); b.classList.toggle('done', i<current);
            b.setAttribute('aria-current', i===current ? 'step' : 'false');
          });
        }
        function stop() { running = false; if (interval) clearInterval(interval); interval = null; paint(); }
        function tick() {
          remaining = Math.max(0, deadline - Date.now()); paint();
          if (remaining <= 0) {
            if (current < cards.length-1) showCard(current+1, false);
            else { stop(); }
          }
        }
        function start() {
          if (running) return;
          if (remaining <= 0) remaining = duration;
          running = true; deadline = Date.now()+remaining;
          if (interval) clearInterval(interval);
          interval = setInterval(tick, 200); paint();
        }
        function showCard(i, restart) {
          stop(); current = (i+cards.length)%cards.length;
          cards.forEach((card,k) => card.classList.toggle('active', k===current));
          if (restart) remaining = duration;
          paint();
          if (panel.classList.contains('active') && panel.closest('.slide')?.classList.contains('active')) start();
        }
        pauseBtn.addEventListener('click', () => { if (running) { remaining=Math.max(0,deadline-Date.now()); stop(); } else start(); });
        prevBtn.addEventListener('click', () => showCard(current-1, true));
        nextBtn.addEventListener('click', () => showCard(current+1, true));
        const originalTabHandler = Array.from(document.querySelectorAll('.seg-btn')).find(b => b.dataset.target==='s2-a');
        if (originalTabHandler) originalTabHandler.addEventListener('click', () => { if (panel.classList.contains('active')) start(); });
        const otherTab = Array.from(document.querySelectorAll('.seg-btn')).find(b => b.dataset.target==='s2-b');
        if (otherTab) otherTab.addEventListener('click', stop);
        document.addEventListener('slide2-enter', () => { if (panel.classList.contains('active') && panel.closest('.slide')?.classList.contains('active')) start(); });
        document.addEventListener('slide2-exit', stop);
        showCard(0, true);
      })();

      document.querySelectorAll('.diagram-frame').forEach(frame => {
        frame.addEventListener('click', () => {
          const img = frame.querySelector('img');
          if (!img) return;
          lightboxImg.src = img.src;
          lightboxCap.textContent = frame.dataset.caption || '';
          lightbox.classList.add('open');
        });
      });
      lightbox.addEventListener('click', () => lightbox.classList.remove('open'));

      document.getElementById('btnPrev').addEventListener('click', retreat);
      document.getElementById('btnNext').addEventListener('click', advance);
      document.getElementById('btnCloseOv').addEventListener('click', () => toggleOverview(false));

      btnOverview.addEventListener('click', () => toggleOverview());
      /* Tema claro/oscuro (oscuro por defecto; se recuerda la elección) */
      (function () {
        try { if (localStorage.getItem('turbineh-theme') === 'light') document.body.classList.remove('dark'); } catch (e) {}
        document.getElementById('btnTheme').addEventListener('click', () => {
          const dark = document.body.classList.toggle('dark');
          try { localStorage.setItem('turbineh-theme', dark ? 'dark' : 'light'); } catch (e) {}
        });
      })();
      document.getElementById('btnFull').addEventListener('click', () => {
        if (!document.fullscreenElement) document.documentElement.requestFullscreen?.();
        else document.exitFullscreen?.();
      });

      document.addEventListener('keydown', (e) => {
        if (e.target.tagName === 'INPUT' || e.target.tagName === 'TEXTAREA') return;
        const k = e.key.toLowerCase();
        if (e.key === 'Escape') {
          if (lightbox.classList.contains('open')) { lightbox.classList.remove('open'); return; }
          if (overview.classList.contains('open')) { toggleOverview(false); return; }
        }
        if (lightbox.classList.contains('open')) return;
        if (e.key === 'ArrowRight' || e.key === 'PageDown' || e.key === ' ') {
          if (!overview.classList.contains('open')) { e.preventDefault(); advance(); }
        } else if (e.key === 'ArrowLeft' || e.key === 'PageUp') {
          if (!overview.classList.contains('open')) { e.preventDefault(); retreat(); }
        } else if (e.key === 'ArrowDown') {
          if (!overview.classList.contains('open') && stepsActive() && revealed < stepItems.length) { e.preventDefault(); stepForward(); }
        } else if (e.key === 'ArrowUp') {
          if (!overview.classList.contains('open') && stepsActive() && revealed > 0) { e.preventDefault(); stepBack(); }
        } else if (e.key === 'Home') { go(0); }
        else if (e.key === 'End') { go(total - 1); }
        else if (k === 'g') { toggleOverview(); }
        else if (k === 'f') { document.getElementById('btnFull').click(); }
        else if (k === 't') { document.getElementById('btnTheme').click(); }
      });

      /* Rueda del ratón / trackpad: también va revelando las cards */
      let wheelLock = false;
      document.addEventListener('wheel', (e) => {
        if (overview.classList.contains('open') || lightbox.classList.contains('open')) return;
        if (!stepsActive() || Math.abs(e.deltaY) < 8) return;
        const down = e.deltaY > 0;
        const canMove = down ? revealed < stepItems.length : revealed > 0;
        if (!canMove) return;
        e.preventDefault();
        if (wheelLock) return;
        wheelLock = true;
        setTimeout(() => { wheelLock = false; }, 650);
        down ? stepForward() : stepBack();
      }, { passive: false });

      go(0);
    })();
  
    /* ── Fondo animado: ondas en grises con dithering (shader WebGL) ── */
    (function bgWaves() {
      const cv = document.getElementById('bgfx');
      if (!cv) return;
      const gl = cv.getContext('webgl', { alpha: true, premultipliedAlpha: true, antialias: false });
      if (!gl) { cv.style.display = 'none'; return; }
      const reduce = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
      const vs = 'attribute vec2 p; void main(){ gl_Position = vec4(p, 0., 1.); }';
      const fs = `
        precision mediump float;
        uniform vec2 r; uniform float t; uniform float px;
        float b2(vec2 a){ a = floor(a); return fract(a.x / 2. + a.y * a.y * .75); }
        float b4(vec2 a){ return b2(.5 * a) * .25 + b2(a); }
        float b8(vec2 a){ return b4(.5 * a) * .25 + b2(a); }
        void main(){
          vec2 uv = gl_FragCoord.xy / r;
          vec2 q = (uv - .5) * vec2(r.x / r.y, 1.) * 1.5;
          q += .28 * vec2(sin(q.y * 2.3 + t * .20), cos(q.x * 2.1 - t * .17));
          float w = sin(q.x * 2.2 + sin(q.y * 1.7 + t * .25) * 1.25 + t * .30) * .50
                  + sin(q.y * 3.1 - q.x * 1.3 + t * .22) * .30
                  + sin(length(q) * 3.0 - t * .35) * .20;
          float v = w * .5 + .5;
          float thr = b8(gl_FragCoord.xy / px);
          float hi  = step(thr, smoothstep(.55, .95, v));
          float lo  = step(thr, smoothstep(.20, .70, v));
          float a = lo * .13 + hi * .17;
          gl_FragColor = vec4(vec3(.36) * a, a);
        }`;
      function sh(type, src) { const o = gl.createShader(type); gl.shaderSource(o, src); gl.compileShader(o); return o; }
      const prog = gl.createProgram();
      gl.attachShader(prog, sh(gl.VERTEX_SHADER, vs));
      gl.attachShader(prog, sh(gl.FRAGMENT_SHADER, fs));
      gl.linkProgram(prog);
      if (!gl.getProgramParameter(prog, gl.LINK_STATUS)) { cv.style.display = 'none'; return; }
      gl.useProgram(prog);
      const buf = gl.createBuffer();
      gl.bindBuffer(gl.ARRAY_BUFFER, buf);
      gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1,-1, 1,-1, -1,1, 1,1]), gl.STATIC_DRAW);
      const loc = gl.getAttribLocation(prog, 'p');
      gl.enableVertexAttribArray(loc);
      gl.vertexAttribPointer(loc, 2, gl.FLOAT, false, 0, 0);
      const uR = gl.getUniformLocation(prog, 'r'), uT = gl.getUniformLocation(prog, 't'), uPx = gl.getUniformLocation(prog, 'px');
      let dpr = 1;
      function resize() {
        dpr = Math.min(window.devicePixelRatio || 1, 1.5);
        cv.width = Math.max(1, Math.round(cv.clientWidth * dpr));
        cv.height = Math.max(1, Math.round(cv.clientHeight * dpr));
        gl.viewport(0, 0, cv.width, cv.height);
      }
      new ResizeObserver(() => { resize(); draw(performance.now()); }).observe(cv);
      resize();
      const t0 = performance.now();
      function draw(now) {
        gl.clearColor(0, 0, 0, 0); gl.clear(gl.COLOR_BUFFER_BIT);
        gl.uniform2f(uR, cv.width, cv.height);
        gl.uniform1f(uT, (now - t0) / 1000);
        gl.uniform1f(uPx, 2.5 * dpr);
        gl.drawArrays(gl.TRIANGLE_STRIP, 0, 4);
      }
      function loop(now) { draw(now); requestAnimationFrame(loop); }
      if (reduce) draw(t0 + 4000); else requestAnimationFrame(loop);
    })();

      /* ── Diagram assets: follow the active theme ───────────────────────── */
      (function () {
        const diagrams = Array.from(document.querySelectorAll('img[data-dark]'));
        const lightBoxImg = document.getElementById('lightboxImg');

        function variant(src, dark) {
          if (!src) return src;
          if (dark) return src.replace('img/light/', 'img/dark/');
          return src.replace('img/dark/', 'img/light/');
        }

        function apply() {
          const dark = document.body.classList.contains('dark');
          diagrams.forEach((img) => {
            const next = dark ? img.dataset.dark : img.dataset.light;
            if (img.getAttribute('src') !== next) img.setAttribute('src', next);
          });
          if (lightBoxImg && lightBoxImg.getAttribute('src')) {
            const current = lightBoxImg.getAttribute('src');
            if (current.indexOf('img/') !== -1) {
              const next = variant(current, dark);
              if (next !== current) lightBoxImg.setAttribute('src', next);
            }
          }
        }

        new MutationObserver(apply).observe(document.body, {
          attributes: true,
          attributeFilter: ['class'],
        });
        apply();
      })();
