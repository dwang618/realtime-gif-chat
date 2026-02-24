(() => {
  const gifListEl = document.getElementById('gifList');
  const messagesEl = document.getElementById('messages');
  const roomInput = document.getElementById('roomId');
  const senderInput = document.getElementById('senderId');
  const sendBtn = document.getElementById('sendBtn');
  const uploadBtn = document.getElementById('uploadBtn');
  const fileInput = document.getElementById('fileInput');

  let selectedFileName = null;
  let client = null;

  function appendMessage(html) {
    const div = document.createElement('div');
    div.innerHTML = html;
    messagesEl.appendChild(div);
    messagesEl.scrollTop = messagesEl.scrollHeight;
  }

  async function loadGifList() {
    gifListEl.textContent = '';
    try {
      const res = await fetch('/api/media/local-gifs');
      const list = await res.json();
      if (!Array.isArray(list) || list.length === 0) {
        gifListEl.textContent = '(no gifs found in server folder)';
        return;
      }

      list.forEach(fn => {
        const wrapper = document.createElement('div');
        wrapper.className = 'gif-item';
        const img = document.createElement('img');
        img.src = '/api/media/files/' + encodeURIComponent(fn);
        img.alt = fn;
        wrapper.appendChild(img);
        wrapper.addEventListener('click', () => {
          document.querySelectorAll('.gif-item').forEach(el => el.classList.remove('selected'));
          wrapper.classList.add('selected');
          selectedFileName = fn;
        });
        gifListEl.appendChild(wrapper);
      });
    } catch (e) {
      gifListEl.textContent = '(failed to load gifs)';
      console.error(e);
    }
  }

  function connectStomp() {
    if (client) return;
    const roomId = roomInput.value || 'room-1';

    client = new StompJs.Client({
      webSocketFactory: () => new SockJS('/ws'),
      onConnect: () => {
        appendMessage('<i>Connected to STOMP</i>');
        client.subscribe(`/topic/rooms.${roomId}.gifs`, msg => {
          try {
            const body = JSON.parse(msg.body);
            const html = `<div><strong>${body.senderId}</strong>: <div><img src="${body.gifUrl}" style="max-width:300px"/></div><div>${body.caption || ''}</div></div>`;
            appendMessage(html);
          } catch (e) {
            console.error('invalid message', e);
          }
        });
      },
      onStompError: (frame) => console.error('STOMP error', frame),
      debug: (s) => console.debug(s)
    });

    client.activate();
  }

  function sendSelectedGif() {
    if (!selectedFileName) {
      alert('Select a GIF from the server folder first.');
      return;
    }

    connectStomp();

    const payload = {
      roomId: roomInput.value || 'room-1',
      senderId: senderInput.value || 'anonymous',
      gifUrl: `${location.origin}/api/media/files/${encodeURIComponent(selectedFileName)}`,
      caption: ''
    };

    client.publish({ destination: '/app/chat.sendGif', body: JSON.stringify(payload) });
  }

  async function uploadAndSend() {
    const file = fileInput.files && fileInput.files[0];
    if (!file) { alert('Choose a GIF file first'); return; }

    const form = new FormData();
    form.append('file', file);

    try {
      const res = await fetch('/api/media/upload', { method: 'POST', body: form });
      if (!res.ok) throw new Error('upload failed');
      const body = await res.json();
      // send STOMP message with returned URL
      connectStomp();
      const payload = {
        roomId: roomInput.value || 'room-1',
        senderId: senderInput.value || 'anonymous',
        gifUrl: body.url,
        caption: ''
      };
      client.publish({ destination: '/app/chat.sendGif', body: JSON.stringify(payload) });
      appendMessage(`<i>Uploaded and sent: ${body.fileName}</i>`);
      // reload list to include newly uploaded GIF
      await loadGifList();
    } catch (e) {
      console.error(e);
      alert('Upload failed: ' + e.message);
    }
  }

  sendBtn.addEventListener('click', sendSelectedGif);
  uploadBtn.addEventListener('click', uploadAndSend);

  // auto-load
  loadGifList();
  // connect when user interacts (or you can connect immediately)
  roomInput.addEventListener('change', () => { if (client) client.deactivate(); client = null; });
})();
