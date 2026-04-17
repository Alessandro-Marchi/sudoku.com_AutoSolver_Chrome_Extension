const script = document.createElement('script');
script.src = chrome.runtime.getURL('hooksWrapper.js');
script.onload = () => script.remove();
document.documentElement.appendChild(script);










