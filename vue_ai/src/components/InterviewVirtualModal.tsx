import { useEffect, useRef, useState } from 'react'
import AvatarPlatform from '../testSdk/3.1.2.1002/avatar-sdk-web_3.1.2.1002/index.js'
import axios from 'axios'
import { useEffect as useEffectCamera, useRef as useRefCamera } from 'react'
import ReactEcharts from 'echarts-for-react'
import { message } from 'antd'
import React from 'react'
import * as qiniu from 'qiniu-js';

// 添加API基础URL配置
const API_BASE_URL = process.env.NODE_ENV === 'development' ? 'http://localhost:8080' : '';

// 现代化主题配色
const THEME = {
  primary: '#3E7BFA',       // 主色调：专业蓝色
  secondary: '#00C4B4',     // 辅助色：科技感绿色
  dark: '#1A1F36',          // 背景深色
  darkAlt: '#2A3052',       // 深色变体
  light: '#F7F9FC',         // 背景浅色
  text: '#2E384D',          // 主文本色
  textLight: '#8492A6',     // 次要文本色
  success: '#13CE66',       // 成功色
  warning: '#FFBA00',       // 警告色
  error: '#FF5252',         // 错误色
  border: '#E0E6ED',        // 边框色
  shadow: '0 4px 12px rgba(0,0,0,0.1)', // 阴影
  gradient: 'linear-gradient(135deg, #3E7BFA 0%, #00C4B4 100%)'
};

// axios全局错误拦截
axios.interceptors.response.use(
  res => res,
  err => {
    message.error(err?.response?.data?.msg || err.message || '网络异常，请重试');
    return Promise.reject(err);
  }
);

const InitAppInfo = {
   serverUrl: 'wss://avatar.cn-huadong-1.xf-yun.com/v1/interact',
    appId: '9669cfd2',
    apiKey: 'd7e44872acc4c45bb5f8cc496515cbb4',
    apiSecret: 'ZWRjNjQzNTBhMzc3Yjg4MjM5MWY1ZTA2',
    sceneId: '202770937693736960',
}

const defaultAvatarParams = {
  avatar_id: '110117005',
  width: 600,
  height: 900,
  mask_region: [0, 0, 1080, 1920],
  scale: 1,
  move_h: 0,
  move_v: 0,
  audio_format: 1,
}

const defaultTTS = {
  vcn: 'x4_lingxiaoyu_assist',
  speed: 50,
  pitch: 50,
  volume: 100,
}

const defaultBackground = {
  enabled: true,
  type: 'url',
  data: '',
}

// 现代按钮样式
const buttonStyle: React.CSSProperties = {
  padding: '12px 24px',
  fontSize: 16,
  fontWeight: 600,
  borderRadius: 8,
  border: 'none',
  background: THEME.gradient,
  color: '#fff',
  cursor: 'pointer',
  transition: 'all 0.2s ease',
  boxShadow: '0 4px 12px rgba(62, 123, 250, 0.2)',
  display: 'inline-flex',
  alignItems: 'center',
  justifyContent: 'center',
  marginRight: 16,
};

// 表单控件样式
const inputStyle: React.CSSProperties = {
  width: '100%',
  padding: '12px 16px',
  borderRadius: 8,
  border: `1px solid ${THEME.border}`,
  fontSize: 16,
  color: THEME.text,
  background: THEME.light,
  outline: 'none',
};

// 卡片样式
const cardStyle: React.CSSProperties = {
  background: '#fff',
  borderRadius: 16,
  padding: 24,
  boxShadow: THEME.shadow,
  marginBottom: 24,
  border: `1px solid ${THEME.border}`,
};

// 摄像头预览组件
const CameraPreview = () => {
  const videoRef = useRefCamera<HTMLVideoElement>(null);
  useEffectCamera(() => {
    let stream: MediaStream;
    navigator.mediaDevices.getUserMedia({ video: true, audio: false })
      .then(s => {
        stream = s;
        if (videoRef.current) {
          videoRef.current.srcObject = stream;
        }
      });
    return () => {
      if (stream) {
        stream.getTracks().forEach(track => track.stop());
      }
    };
  }, []);
  return (
    <div style={{ textAlign: 'center', margin: '16px 0' }}>
      <video
        ref={videoRef}
        autoPlay
        style={{ width: 320, height: 240, borderRadius: 8, border: '1px solid #ccc', background: '#000' }}
      />
      <div style={{ fontSize: 12, color: '#888' }}>摄像头预览</div>
    </div>
  );
};

// 视频播放失败友好提示
const VideoWithErrorTip = React.forwardRef(({ src, ...props }: any, ref) => {
  const [error, setError] = useState(false);
  return error ? (
    <div style={{color:'#ff5252',padding:16}}>视频加载失败，请刷新或联系管理员</div>
  ) : (
    <video ref={ref} src={src} {...props} onError={() => setError(true)} />
  );
});

// 视频作答区组件
const VideoAnswerPanel = ({
  videoPreviewRef,
  videoUrl,
  isRecording,
  isVideoMode,
  onStartRecording,
  onStopRecording,
  onReRecord,
  onFinishVideoAnswer,
  onClose,
  isWaitingAIFeedback,
  isFrozen,
  userReady,
  onUserReady
}: any) => {
  if (!isVideoMode) return null;
  return (
    <div style={{
      background: 'linear-gradient(120deg, #232a3b 60%, #181c24 100%)',
      borderRadius: 18,
      padding: 32,
      minWidth: 400,
      color: '#fff',
      textAlign: 'center',
      margin: '24px 0',
      boxShadow: '0 4px 24px 0 rgba(0,255,231,0.10)',
      border: '1.5px solid #00ffe7',
      position: 'relative'
    }}>
      <h3 style={{
        fontWeight: 700,
        fontSize: 22,
        background: 'linear-gradient(90deg, #00ffe7 0%, #5f72bd 100%)',
        WebkitBackgroundClip: 'text',
        WebkitTextFillColor: 'transparent',
        marginBottom: 18
      }}>视频作答</h3>
      <div style={{ position: 'relative', display: 'inline-block' }}>
        <VideoWithErrorTip 
          ref={videoPreviewRef} 
          src={videoUrl} 
          muted={true} 
          style={{ 
            width: 360, 
            height: 240, 
            background: '#000', 
            borderRadius: 12, 
            border: '1.5px solid #00ffe7', 
            boxShadow: '0 1.5px 8px 0 #00ffe7' 
          }} 
          controls={!!videoUrl} 
          autoPlay 
        />
        {/* 玻璃板模糊层 */}
        {isFrozen && (
          <div style={{
            position: 'absolute',
            left: 0, top: 0, right: 0, bottom: 0,
            background: 'rgba(24,28,36,0.35)',
            backdropFilter: 'blur(6px)',
            WebkitBackdropFilter: 'blur(6px)',
            zIndex: 2,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: '#00ffe7',
            fontSize: 20,
            fontWeight: 600
          }}>
            AI点评中...
          </div>
        )}
      </div>
      
      {/* 用户准备按钮 - 当未录制且没有已录制视频时显示 */}
      {!isRecording && !videoUrl && !userReady && (
        <div style={{ marginTop: 20, marginBottom: 16 }}>
          <button 
            onClick={onUserReady}
            style={{
              padding: '10px 24px',
              fontSize: 16,
              fontWeight: 600,
              borderRadius: 8,
              background: 'linear-gradient(90deg, #00ffe7 0%, #3E7BFA 100%)',
              color: '#181c24',
              border: 'none',
              cursor: 'pointer',
              boxShadow: '0 0 10px rgba(0,255,231,0.5)',
              animation: 'pulse 1.5s infinite'
            }}
          >
            我准备好了，开始答题
          </button>
          <style>
            {`@keyframes pulse { 
              0% { box-shadow: 0 0 5px rgba(0,255,231,0.5); } 
              50% { box-shadow: 0 0 20px rgba(0,255,231,0.8); } 
              100% { box-shadow: 0 0 5px rgba(0,255,231,0.5); }
            }`}
          </style>
        </div>
      )}
      
      {/* 录制时红点闪烁提示 */}
      {isRecording && (
        <div style={{ marginBottom: 8 }}>
          <span style={{
            display: 'inline-block',
            width: 12,
            height: 12,
            borderRadius: '50%',
            background: '#ff5252',
            marginRight: 8,
            animation: 'blinker 1s linear infinite'
          }} />
          正在录制...
          <style>
            {`@keyframes blinker { 50% { opacity: 0.2; } }`}
          </style>
        </div>
      )}
      <div style={{ marginTop: 16, display: 'flex', justifyContent: 'center', gap: 16 }}>
        {isRecording && (
          <button 
            onClick={(e) => {
              e.preventDefault(); // 防止表单提交
              console.log('VideoAnswerPanel: 点击停止录制');
              onStopRecording(); 
            }} 
            type="button"
            style={{ 
              padding: '8px 24px',
              fontSize: 16,
              fontWeight: 600,
              borderRadius: 8,
              background: 'linear-gradient(90deg, #ff5252 0%, #5f72bd 100%)',
              color: '#fff',
              marginRight: 0,
              border: 'none',
              cursor: 'pointer'
            }}
          >
            停止录制
          </button>
        )}
        {videoUrl && !isRecording && (
          <>
            <button 
              onClick={(e) => {
                e.preventDefault(); // 防止表单提交
                console.log('VideoAnswerPanel: 点击重新录制');
                onReRecord();
              }} 
              type="button"
              style={{ 
                padding: '8px 24px',
                fontSize: 16,
                fontWeight: 600,
                borderRadius: 8,
                background: 'linear-gradient(90deg, #5f72bd 0%, #00ffe7 100%)',
                color: '#fff',
                border: 'none',
                cursor: isWaitingAIFeedback ? 'not-allowed' : 'pointer',
                opacity: isWaitingAIFeedback ? 0.6 : 1
              }} 
              disabled={isWaitingAIFeedback}
            >
              重新录制
            </button>
            <button 
              onClick={(e) => {
                e.preventDefault(); // 防止表单提交
                console.log('VideoAnswerPanel: 点击回答完毕');
                onFinishVideoAnswer();
              }} 
              type="button"
              style={{ 
                padding: '8px 24px',
                fontSize: 16,
                fontWeight: 600,
                borderRadius: 8,
                background: 'linear-gradient(90deg, #00ffe7 0%, #5f72bd 100%)',
                color: '#181c24',
                border: 'none',
                cursor: isWaitingAIFeedback ? 'not-allowed' : 'pointer',
                opacity: isWaitingAIFeedback ? 0.6 : 1
              }} 
              disabled={isWaitingAIFeedback}
            >
              回答完毕
            </button>
          </>
        )}
      </div>
      {/* AI回复中loading动画 */}
      {isWaitingAIFeedback && (
        <div style={{ marginTop: 18, color: '#00ffe7', fontSize: 16, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
          <span style={{
            display: 'inline-block',
            width: 18,
            height: 18,
            border: '3px solid #00ffe7',
            borderTop: '3px solid #222',
            borderRadius: '50%',
            marginRight: 8,
            animation: 'spin 1s linear infinite'
          }} />
          AI回复中...
          <style>
            {`@keyframes spin { 100% { transform: rotate(360deg); } }`}
          </style>
        </div>
      )}
      <button onClick={onClose} style={{ ...buttonStyle, marginTop: 18, padding: '6px 18px', fontSize: 14, borderRadius: 8, background: 'linear-gradient(90deg, #444 0%, #5f72bd 100%)', color: '#fff', marginRight: 0, opacity: isWaitingAIFeedback ? 0.6 : 1 }} disabled={isWaitingAIFeedback}>关闭</button>
    </div>
  );
};

// 中文label映射
const poseLabelMap: Record<string, string> = {
  expression: '表情丰富度',
  lean_score: '身体前倾',
  posture_straight: '坐姿端正',
  head_tilt: '头部倾斜',
  hands_visible: '双手可见',
  eye_focus: '视线专注',
  shoulder_twist: '肩膀扭转',
  hand_position: '手部位置',
  hand_activity: '手部活跃度',
};
const expressionLabelMap: Record<string, string> = {
  happy: '高兴',
  serious: '严肃',
  surprised: '惊讶',
  sad: '悲伤',
  confused: '困惑',
  neutral: '中性',
};

// 分数区间解释
function getScoreComment(score: number) {
  if (score >= 80) return '表现优秀';
  if (score >= 60) return '表现良好';
  if (score >= 40) return '有待提升';
  if (score >= 20) return '需注意';
  return '明显不足';
}
// 个性化建议生成
function getAdvice(poseScore: Record<string, number> | null, expressionScore: Record<string, number> | null) {
  if (!poseScore && !expressionScore) return '';
  // 简单示例：根据主要分数给建议
  if (expressionScore) {
    const maxExp = Object.entries(expressionScore).reduce<[string, number]>((a, b) => a[1] > b[1] ? a : b, ["", 0]);
    if (maxExp[0] === 'happy' && maxExp[1] > 0.5) return '保持微笑，亲和力更强！';
    if (maxExp[0] === 'serious' && maxExp[1] > 0.5) return '表情较严肃，适当放松有助于沟通。';
    if (maxExp[0] === 'confused' && maxExp[1] > 0.5) return '表情略显困惑，建议自信表达。';
  }
  if (poseScore) {
    if ((poseScore['posture_straight'] ?? 0) < 0.3) return '注意坐姿端正，给人更好印象。';
    if ((poseScore['eye_focus'] ?? 0) < 0.5) return '多与面试官保持眼神交流。';
    if ((poseScore['hand_activity'] ?? 0) < 0.2) return '适当手势有助于表达。';
  }
  return '整体表现良好，继续保持！';
}

// 新增：AI聚合分析请求
async function fetchAIAggregateReport(allResults: any[], sessionId: string | null) {
  const userId = localStorage.getItem('userId') || 'test-user';
  const token = localStorage.getItem('token') || 'test-token';
  try {
    const res = await axios.post(
      `${API_BASE_URL}/api/interview/aggregate-report`,
      { results: allResults, sessionId },
      { headers: { userId, token } }
    );
    return res.data?.data || {};
  } catch (e) {
    console.error('获取AI聚合分析失败:', e);
    return { 
      advantages: 'AI分析暂不可用', 
      disadvantages: '', 
      advice: '',
      totalScore: 0,
      abilities: {},
      recommendations: []
    };
  }
}

// 响应式主容器样式
const reportMainStyle: React.CSSProperties = {
  width: '100%',
  maxWidth: 1400,
  margin: '0 auto',
  display: 'flex',
  gap: 40,
  alignItems: 'flex-start',
  flexWrap: 'wrap',
};
const reportLeftStyle: React.CSSProperties = {
  flex: 1,
  minWidth: 380,
  maxWidth: 520,
  display: 'flex',
  flexDirection: 'column',
  gap: 0,
};
const reportRightStyle: React.CSSProperties = {
  flex: 1.2,
  minWidth: 420,
  maxWidth: 700,
  display: 'flex',
  flexDirection: 'column',
  gap: 0,
};

// 英文到中文的映射
const typeLabelMap: Record<string, string> = {
  technical: '技术类',
  behavioral: '行为类',
  comprehensive: '综合类',
  backend: '后端',
  frontend: '前端',
  ai: 'AI算法',
  leadership: '领导力',
  project: '项目管理',
  general: '通用',
  team: '团队',
};
const scenarioLabelMap: Record<string, string> = {
  backend: '后端',
  frontend: '前端',
  ai: 'AI算法',
  leadership: '领导力',
  project: '项目管理',
  general: '通用',
  team: '团队',
};
const difficultyLabelMap: Record<string, string> = {
  easy: '简单',
  medium: '中等',
  hard: '困难',
};

// 添加 AIReport 接口定义
interface AIReport {
  advantages?: string;
  disadvantages?: string;
  advice?: string;
  recommendations: any[];
  totalScore?: number;
  abilities?: Record<string, number>;
}

function InterviewVirtualModal() {
  const interativeRef = useRef<any>()
  const [subtitle, setSubtitle] = useState('')
  const [inputText, setInputText] = useState('')
  const [current, setCurrent] = useState(0)
  const [answering, setAnswering] = useState(false)
  const [loading, setLoading] = useState(false)
  const [started, setStarted] = useState(false)
  const playerContainerRef = useRef<HTMLDivElement>(null)
  const [followup, setFollowup] = useState('')
  const [isFollowup, setIsFollowup] = useState(false)
  const [showVideoModal, setShowVideoModal] = useState(false)
  const [isRecording, setIsRecording] = useState(false)
  const [mediaRecorder, setMediaRecorder] = useState<any>(null)
  const [videoUrl, setVideoUrl] = useState<string | null>(null)
  const [videoBlob, setVideoBlob] = useState<Blob | null>(null)
  const videoStreamRef = useRef<MediaStream | null>(null)
  const videoPreviewRef = useRef<HTMLVideoElement>(null)
  const chunksRef = useRef<any[]>([])
  const [isVideoMode, setIsVideoMode] = useState(false)
  const [appendMode, setAppendMode] = useState(false)
  const [isWaitingAIFeedback, setIsWaitingAIFeedback] = useState(false)
  const [videoStream, setVideoStream] = useState<MediaStream | null>(null);
  const [isFrozen, setIsFrozen] = useState(false); // 玻璃板冻结
  const mediaRecorderRef = useRef<MediaRecorder | null>(null);
  const [pendingAutoRecord, setPendingAutoRecord] = useState(false);
  const [userReady, setUserReady] = useState(false); // 新增：用户准备状态
  const [poseScore, setPoseScore] = useState<any>(null); // 肢体分数
  const [expressionScore, setExpressionScore] = useState<any>(null); // 表情分数
  const [evaluation, setEvaluation] = useState<any>(null); // 语音评测分数
  const [allResults, setAllResults] = useState<any[]>([]);
  const [showReport, setShowReport] = useState(false);
  // 隐私声明弹窗
  const [showPrivacy, setShowPrivacy] = useState(true);
  // 全局loading动画
  const [globalLoading, setGlobalLoading] = useState(false);
  // 修改 aiReport 状态定义
  const [aiReport, setAiReport] = useState<AIReport>({ recommendations: [] });

  // 新增岗位/场景/难度选择与题目状态
  const [position, setPosition] = useState('');
  const [scenario, setScenario] = useState('');
  const [difficulty, setDifficulty] = useState('');
  const [aiQuestions, setAiQuestions] = useState<any[]>([]);
  const [sessionId, setSessionId] = useState<string | null>(null);

  // 新增：题库选项和题目动态获取
  const [typeOptions, setTypeOptions] = useState<string[]>([]);
  const [scenarioOptions, setScenarioOptions] = useState<string[]>([]);
  const [difficultyOptions, setDifficultyOptions] = useState<string[]>([]);

  // 1. 新增 reportData 状态
  const [reportData, setReportData] = useState<any>(null);

  // 快速模式 - 立即显示AI反馈，后台处理评测（默认启用）
  const [fastMode, setFastMode] = useState(true);

  // 新增：控制生成报告按钮显示
  const [showGenerateReportButton, setShowGenerateReportButton] = useState(false);

  // 初始化SDK
  const initSDK = () => {
    if (!interativeRef.current) {
      interativeRef.current = new (AvatarPlatform as any)({ ...InitAppInfo })
    }
  }

  // 设置API信息
  const setApiInfo = () => {
    if (!interativeRef.current) return
    interativeRef.current.setApiInfo({ ...InitAppInfo })
  }

  // 设置全局参数
  const setGlobalParams = () => {
    if (!interativeRef.current) return
    interativeRef.current.setGlobalParams({
      avatar_dispatch: { interactive_mode: 0, content_analysis: 0 },
      stream: {
        protocol: 'xrtc',
        alpha: 0,
        bitrate: 1000000,
        fps: 25,
      },
      avatar: defaultAvatarParams,
      tts: defaultTTS,
      subtitle: {
        subtitle: 1,
        font_color: '#ffffff',
      },
      background: defaultBackground,
    })
  }

  // 启动虚拟人
  const startAvatar = async () => {
    if (!interativeRef.current) return
    setLoading(true)
    try {
      interativeRef.current.createPlayer()
      await interativeRef.current.start({
        wrapper: playerContainerRef.current,
        width: 600,
        height: 900,
        avatar: defaultAvatarParams,
        tts: defaultTTS,
        background: defaultBackground,
      })
      interativeRef.current.on('subtitle_info', (data: any) => {
        setSubtitle(data?.text || '')
      })
      setLoading(false)
    } catch (error) {
      console.error('启动虚拟人失败:', error)
      setLoading(false)
    }
  }

  // 停止虚拟人
  const stopAvatar = () => {
    if (interativeRef.current) {
      try {
        // 先解绑所有事件监听器
        if (interativeRef.current.off) {
          interativeRef.current.off('frame_stop');
          interativeRef.current.off('subtitle_info');
        }
        // 再停止和销毁
        interativeRef.current?.stop();
        interativeRef.current?.destroy();
      } catch (error) {
        console.error('停止虚拟人失败:', error);
      }
    }
    interativeRef.current = undefined;
  }

  // 让虚拟人播报面试题
  const speakQuestion = async (question: string) => {
    if (!interativeRef.current) return
    setAnswering(false)
    setSubtitle('')
    setInputText('')
    try {
      await interativeRef.current.writeText(question, { tts: defaultTTS })
    } catch (error) {
      console.error('播报题目失败:', error)
    }
  }

  // AI点评与追问接口，支持追加模式
  const fetchAIFeedback = async (question: string, answer: string, appendMode: boolean) => {
    try {
      const userId = localStorage.getItem('userId') || 'test-user'
      const token = localStorage.getItem('token') || 'test-token'
      const res = await axios.post(
        `${API_BASE_URL}/api/interview/ai-feedback`,
        { question, answer, appendMode },
        { headers: { userId, token } }
      )
      if (res.data && res.data.data) {
        return res.data.data // { comment, followup }
      }
      return res.data
    } catch (e) {
      return { comment: 'AI点评暂不可用', followup: '' }
    }
  }

  // 只负责 setIsVideoMode(true) 和重置状态，不再 getUserMedia
  const handleVideoAnswerStart = () => {
    setVideoUrl(null);
    setVideoBlob(null);
    setIsVideoMode(true);
    setShowVideoModal(true);
    // 新增：初始设置为未准备好状态
    setUserReady(false);
  };

  // isVideoMode 为 true 时再 getUserMedia
  useEffect(() => {
    if (!isVideoMode) return;
    let localStream: MediaStream;
    (async () => {
      try {
        setGlobalLoading(true);
        localStream = await navigator.mediaDevices.getUserMedia({ video: true, audio: true });
        setVideoStream(localStream);
        setGlobalLoading(false);
      } catch (e) {
        alert('无法访问摄像头或麦克风');
        setIsVideoMode(false);
        setShowVideoModal(false);
        setGlobalLoading(false);
        message.error('无法访问摄像头或麦克风，请检查浏览器权限设置');
      }
    })();
    return () => {
      if (localStream) {
        localStream.getTracks().forEach(track => track.stop());
      }
    };
    // eslint-disable-next-line
  }, [isVideoMode]);

  // videoStream 变化时自动绑定流，但不再自动开始录制，而是等待用户准备好
  useEffect(() => {
    if (videoStream && videoPreviewRef.current) {
      videoPreviewRef.current.srcObject = videoStream;
      videoPreviewRef.current.play();
      // 不再自动开始录制，等待用户点击"我准备好了"
      // startRecording();
    }
    return () => {
      if (videoPreviewRef.current) videoPreviewRef.current.srcObject = null;
    };
    // eslint-disable-next-line
  }, [videoStream]);
  
  // 监听用户准备状态，准备好后开始录制
  useEffect(() => {
    if (userReady && videoStream && !isRecording) {
      startRecording();
    }
  }, [userReady, videoStream, isRecording]);

  // 关闭摄像头（全部答题结束或关闭时）
  const closeCamera = () => {
    if (videoStream) {
      videoStream.getTracks().forEach(track => track.stop());
      setVideoStream(null);
      if (videoPreviewRef.current) {
        videoPreviewRef.current.srcObject = null;
      }
    }
  };

  // 开始录制
  const startRecording = () => {
    if (!videoStream) return;
    const recorder = new MediaRecorder(videoStream);
    mediaRecorderRef.current = recorder;
    chunksRef.current = [];
    
    recorder.ondataavailable = e => {
      console.log('收到录制数据:', e.data.size);
      if (e.data.size > 0) chunksRef.current.push(e.data);
    };
    
    recorder.onstop = () => {
      console.log('录制停止事件触发', chunksRef.current.length);
      try {
        if (chunksRef.current.length > 0) {
      const blob = new Blob(chunksRef.current, { type: 'video/webm' });
          console.log('生成视频Blob:', blob.size);
      setVideoBlob(blob);
          const url = URL.createObjectURL(blob);
          console.log('生成视频URL:', url);
          setVideoUrl(url);
        } else {
          console.warn('录制停止但没有数据');
          message.error('录制可能未捕获到数据，请重试');
        }
      } catch (error) {
        console.error('处理录制数据时出错:', error);
        message.error('处理录制数据失败');
      }
    };
    
    try {
    recorder.start();
      console.log('开始录制');
    setIsRecording(true);
    } catch (error) {
      console.error('开始录制失败:', error);
      message.error('无法开始录制，请检查摄像头权限');
    }
  };

  // 停止录制
  const stopRecording = () => {
    try {
      console.log('开始执行停止录制', !!mediaRecorderRef.current);
      
      if (mediaRecorderRef.current && mediaRecorderRef.current.state !== 'inactive') {
        // 保存当前的chunks，用于手动创建预览
        const currentChunks = [...chunksRef.current];
        
        mediaRecorderRef.current.stop();
        console.log('已停止录制器');
        
        // 无论recorder.onstop是否触发，我们都直接处理视频数据
        setTimeout(() => {
          console.log('手动创建视频预览', currentChunks.length);
          if (currentChunks.length > 0) {
            const blob = new Blob(currentChunks, { type: 'video/webm' });
            console.log('手动创建Blob成功:', blob.size);
            setVideoBlob(blob);
            const url = URL.createObjectURL(blob);
            console.log('手动创建URL成功:', url);
            setVideoUrl(url);
          }
          setIsRecording(false); // 确保在视频URL设置后再设置非录制状态
          setUserReady(false); // 重置用户准备状态，防止自动重新录制
        }, 500); // 给录制器一点时间完成处理
      } else {
        console.log('录制器不存在或已处于inactive状态');
        
        // 如果录制器不存在但有录制数据，也尝试处理预览
        if (chunksRef.current.length > 0) {
          const blob = new Blob(chunksRef.current, { type: 'video/webm' });
          setVideoBlob(blob);
          setVideoUrl(URL.createObjectURL(blob));
          console.log('已从现有chunks创建预览');
          setIsRecording(false); // 确保在视频URL设置后再设置非录制状态
          setUserReady(false); // 重置用户准备状态，防止自动重新录制
        }
      }
    } catch (error) {
      console.error('停止录制时发生错误:', error);
      message.error('录制停止异常，请重试');
      setIsRecording(false); // 出错时也要确保状态正确
      setUserReady(false); // 重置用户准备状态，防止自动重新录制
    }
  };

  // 重新录制
  const handleReRecord = () => {
    setVideoUrl(null);
    setVideoBlob(null);
    setIsRecording(false);
    // 重置chunks，避免与之前录制的内容混合
    chunksRef.current = [];
    // 设置用户准备状态为true，触发自动开始录制
    setUserReady(true);
    console.log('重新录制：重置状态并准备开始录制');
  };

  // 注册 frame_stop 事件监听器，实现虚拟人播报完自动录制
  useEffect(() => {
    if (!interativeRef.current) return;
    
    const handler = () => {
      if (pendingAutoRecord) {
        setIsFrozen(false);
        setIsVideoMode(true);
        setShowVideoModal(true);
        setTimeout(() => {
          startRecording();
          setIsWaitingAIFeedback(false);
          setPendingAutoRecord(false);
        }, 0);
      }
    };
    
    // 防止重复添加监听器
    try {
      if (interativeRef.current.off) interativeRef.current.off('frame_stop', handler);
      if (interativeRef.current.on) interativeRef.current.on('frame_stop', handler);
    } catch (e) {
      console.error('设置frame_stop事件监听失败', e);
    }
    
    return () => {
      try {
        if (interativeRef.current && interativeRef.current.off) {
          interativeRef.current.off('frame_stop', handler);
        }
      } catch (e) {
        console.error('移除frame_stop事件监听失败', e);
      }
    };
    // eslint-disable-next-line
  }, [pendingAutoRecord]);

  // 视频作答：录制完成后点击"回答完毕"
  const handleFinishVideoAnswer = async () => {
    console.log('执行回答完毕函数', { 
      isRecording, 
      hasBlob: !!videoBlob, 
      chunksLength: chunksRef.current.length,
      currentQuestion: isFollowup ? followup : aiQuestions[current]?.question,
      existingResults: allResults.length,
      fastMode
    });
    
    if (isRecording) {
      // 如果还在录制中，先停止录制
    stopRecording();
      // 给一点时间让录制停止和blob生成
      await new Promise(resolve => setTimeout(resolve, 600));
    }
    
    if (isWaitingAIFeedback) {
      console.log('AI反馈等待中，忽略操作');
      return;
    }
    
    // 确保有视频数据
    if (!videoBlob && chunksRef.current.length === 0) {
      console.error('没有视频数据可提交');
      message.error('录制数据不完整，请重新录制');
      return;
    }
    
    setIsFrozen(true); // 挂起玻璃板
    setIsWaitingAIFeedback(true);
    setAnswering(true);
    setSubtitle('正在上传视频...');
    setGlobalLoading(true);
    let timeoutId: any = null;
    try {
      // 录制结束后，获取最新blob
      let blob = videoBlob;
      if (!blob && chunksRef.current.length > 0) {
        blob = new Blob(chunksRef.current, { type: 'video/webm' });
        setVideoBlob(blob);
        setVideoUrl(URL.createObjectURL(blob));
      }
      
      console.log('准备上传视频', { blobSize: blob?.size });
      if (!blob) throw new Error('视频数据不存在或无效');
      
      const userId = localStorage.getItem('userId') || 'test-user';
      const token = localStorage.getItem('token') || 'test-token';
      // 1. 获取七牛云上传凭证
      const qiniuRes = await axios.get(`${API_BASE_URL}/api/ai-interview/qiniu/upload-token`, {
        headers: { userId, token }
      });
      const { uploadToken, domain } = qiniuRes.data;
      // 2. 构造唯一key
      const key = `videos/${Date.now()}_${userId}.webm`;
      // 3. 上传到七牛云
      if (!blob) throw new Error('视频数据不存在');
      const observable = qiniu.upload(blob as File, key, uploadToken, {}, {});
      let uploadSuccess = false;
      let lastError = null;
      for (let i = 0; i < 3 && !uploadSuccess; i++) {
        try {
          await new Promise((resolve, reject) => {
            observable.subscribe({
              next(res: any) {
                setSubtitle(`视频上传中...${Math.round(res.total.percent)}%`);
              },
              error(err: any) { reject(err); },
              complete(res: any) { resolve(res); }
            });
          });
          uploadSuccess = true;
        } catch (err) {
          lastError = err;
          if (i < 2) setSubtitle('上传失败，正在重试...');
        }
      }
      if (!uploadSuccess) throw lastError || new Error('视频上传失败');
      // 4. 拼接视频url
      const videoUrlQiniu = `${domain}/${key}`;
      
      // 快速模式处理逻辑
      if (fastMode) {
        setSubtitle('快速模式：获取AI反馈...');
        
        try {
          // 调用快速反馈接口
          const quickRes = await axios.post(`${API_BASE_URL}/api/interview/quick-feedback`, {
            question: isFollowup ? followup : aiQuestions[current]?.question || '',
            videoUrl: videoUrlQiniu,
            sessionId,
            questionId: isFollowup ? null : aiQuestions[current]?.id,
            appendMode
          }, {
            headers: { userId, token }
          });
          
          const comment = quickRes.data?.data?.comment || 'AI点评生成中...';
          const nextFollowup = quickRes.data?.data?.followup || '';
          const asrText = quickRes.data?.data?.text || '';
          const evaluation = quickRes.data?.data?.evaluation || null;
          const answerId = quickRes.data?.data?.answerId; // 获取后端创建的answerId
          
          // 虚拟人播报点评
          await interativeRef.current.writeText('AI点评：' + comment, { tts: defaultTTS });
          if (interativeRef.current?.player?.resume) {
            interativeRef.current.player.resume();
          }
          
          // 新增：收集所有题目分数，支持追问历史，但只有在拿到结果时才保存
          setAllResults(prev => {
            const results = [...prev];
            const evaluationStatus = evaluation ? 
              (evaluation.errorMessage ? '评测服务返回错误' : '成功') : 
              '解析超时';
            
            if (isFollowup && results.length > 0) {
              const last = results[results.length - 1];
              if (!last.followups) last.followups = [];
              last.followups.push({ 
                question: isFollowup ? followup : aiQuestions[current]?.question || '', 
                answer: asrText, // 使用识别到的文本
                comment, 
                status: evaluationStatus,
                evaluation,
                answerId, // 添加answerId用于追踪
                videoUrl: videoUrlQiniu // 添加视频URL用于去重
              });
              return results;
            } else {
              return [
                ...results,
                {
                  question: isFollowup ? followup : aiQuestions[current]?.question || '',
                  asrText,  // 使用识别到的文本
                  comment,
                  status: evaluationStatus,
                  evaluation,
                  followups: [],
                  answerId, // 添加answerId用于追踪
                  videoUrl: videoUrlQiniu // 添加视频URL用于去重
                }
              ];
            }
          });
          
          // 删除: 不再重复调用submit-answer接口
          // 快速模式下，数据库记录已经由后端的quick-feedback接口创建
          
          // 处理追问或下一题逻辑
          if (appendMode && nextFollowup) {
            setTimeout(async () => {
              setFollowup(nextFollowup);
              setIsFollowup(true);
              setInputText('');
              setSubtitle('');
              await interativeRef.current.writeText('追问：' + nextFollowup, { tts: defaultTTS });
              setAnswering(false);
              setShowVideoModal(false);
              setVideoUrl(null);
              setVideoBlob(null);
              setPendingAutoRecord(true);
            }, 2000);
          } else {
            setTimeout(() => {
              setIsFollowup(false);
              setFollowup('');
              setShowVideoModal(false);
              setVideoUrl(null);
              setVideoBlob(null);
              if (current < aiQuestions.length - 1) {
                setCurrent(current + 1);
                setAnswering(false);
                setInputText('');
                setSubtitle('');
                speakQuestion(aiQuestions[current + 1]?.question || '');
                // 这里不再直接解除玻璃板和自动录制，交给 frame_stop 事件
                setPendingAutoRecord(true);
              } else {
                // 修改：不再直接显示报告页，而是让虚拟人播报结束语
                setSubtitle('面试题目已全部完成！');
                setAnswering(true);
                closeCamera();
                // 新增：面试完成时，调用后端finish-session接口
                if (sessionId) {
                  const userId = localStorage.getItem('userId') || 'test-user';
                  const token = localStorage.getItem('token') || 'test-token';
                  axios.post(`${API_BASE_URL}/api/ai-interview/finish-session`, { sessionId }, { headers: { userId, token } });
                }
                
                // 新增：让虚拟人播报提示语
                setTimeout(async () => {
                  try {
                    await interativeRef.current.writeText('面试已全部结束！您可以点击下方"生成报告"按钮查看您的面试表现分析报告。', { tts: defaultTTS });
                    // 在虚拟人播报完后显示按钮
                    // 使用frame_stop事件来确保播报完成后再显示按钮
                    const handleFrameStop = () => {
                      setShowGenerateReportButton(true);
                      if (interativeRef.current && interativeRef.current.off) {
                        interativeRef.current.off('frame_stop', handleFrameStop);
                      }
                    };
                    
                    if (interativeRef.current && interativeRef.current.on) {
                      interativeRef.current.on('frame_stop', handleFrameStop);
                    }
                  } catch (e) {
                    console.error('播报结束语失败:', e);
                    // 出错时也显示按钮
                    setShowGenerateReportButton(true);
                  }
                }, 1000);
              }
            }, 2000);
          }
          
          setGlobalLoading(false);
          return; // 快速模式处理完成，直接返回
        } catch (error) {
          console.error('快速反馈获取失败:', error);
          message.error('快速反馈获取失败，将使用普通模式');
          // 失败时回退到普通模式继续执行
        }
      }
      
      // 普通模式（或快速模式失败后）处理逻辑
      setSubtitle('视频上传完成，正在提取音频...');
      // 5. 继续走本地后端处理流程
      const formData = new FormData();
      formData.append('video', blob!, 'answer.webm');
      formData.append('question', isFollowup ? followup : aiQuestions[current]?.question || '');
      formData.append('appendMode', appendMode.toString());
      
      // 添加检查，检查当前视频是否已提交过
      let shouldProceed = true;
      if (allResults.length > 0) {
        // 检查是否已有相同视频URL的记录
        const existingResults = [...allResults];
        const hasSameVideoUrl = existingResults.some(item => {
          // 检查问题ID和视频URL是否相同
          return (isFollowup ? 
            (item.question === followup) : 
            (item.question === aiQuestions[current]?.question)) && 
            item.videoUrl === videoUrlQiniu;
        });
        
        if (hasSameVideoUrl) {
          console.log('普通模式：检测到相同视频URL的记录，跳过重复提交');
          shouldProceed = false;
        }
      }
      
      if (!shouldProceed) {
        message.info('检测到重复提交，已跳过处理');
        setGlobalLoading(false);
        return;
      }
      
      const uploadPromise = axios.post(`${API_BASE_URL}/api/interview/upload-video`, formData, {
        headers: { userId, token },
        onUploadProgress: (progressEvent) => {
          setSubtitle('视频上传中...');
        }
      });
      timeoutId = setTimeout(() => {
        setSubtitle('AI分析较慢，请耐心等待，或稍后重试。');
      }, 30000);
      setSubtitle('视频上传完成，正在提取音频...');
      const uploadRes = await uploadPromise;
      setSubtitle('正在识别语音...');
      setTimeout(() => setSubtitle('正在分析视频帧...'), 1000);
      setTimeout(() => setSubtitle('AI正在分析你的作答，请耐心等待...'), 2000);
      const asrText = uploadRes.data?.data?.text || '';
      let comment = uploadRes.data?.data?.comment || 'AI点评暂不可用';
      let nextFollowup = uploadRes.data?.data?.followup || '';
      const pose = uploadRes.data?.data?.pose || null;
      const expression = uploadRes.data?.data?.expression || null;
      const evaluation = uploadRes.data?.data?.evaluation || null;
      setPoseScore(pose);
      setExpressionScore(expression);
      setEvaluation(evaluation);
      if (comment === 'AI点评暂不可用' && asrText) {
        try {
          const aiRes = await fetchAIFeedback(
            isFollowup ? followup : aiQuestions[current]?.question || '',
            asrText,
            appendMode
          );
          if (aiRes && aiRes.comment && aiRes.comment !== 'AI点评暂不可用') {
            comment = aiRes.comment;
            nextFollowup = aiRes.followup || '';
          }
        } catch (e) {
          // 保持comment为"AI点评暂不可用"
        }
      }
      clearTimeout(timeoutId);
      setSubtitle('');
      
      // 确定评测状态
      const evaluationStatus = evaluation ? 
        (evaluation.errorMessage ? '评测服务返回错误' : '成功') : 
        '解析超时';
      
      // 新增：收集所有题目分数，支持追问历史
      setAllResults(prev => {
        const results = [...prev];
        if (isFollowup && results.length > 0) {
          const last = results[results.length - 1];
          if (!last.followups) last.followups = [];
          last.followups.push({ 
            question: isFollowup ? followup : aiQuestions[current]?.question || '', 
            answer: asrText, 
            comment,
            status: evaluationStatus,
            evaluation
          });
          return results;
        } else {
          return [
            ...results,
        {
          question: isFollowup ? followup : aiQuestions[current]?.question || '',
              asrText,
              comment,
          pose,
          expression,
          evaluation,
              status: evaluationStatus,
              followups: []
        }
          ];
        }
      });
      // 新增：保存答题记录到后端（优化追问处理）
      try {
        // 检查当前是否是针对同一视频的重复请求
        let needSubmit = true;
        
        // 通过比较已有结果中的视频URL来确定是否需要重新提交
        if (allResults.length > 0) {
          const existingResults = [...allResults];
          const currentVideoUrl = videoUrlQiniu;
          const hasSameVideoUrl = existingResults.some(item => {
            // 检查问题ID和视频URL是否相同
            return (isFollowup ? 
              (item.question === followup) : 
              (item.question === aiQuestions[current]?.question)) && 
              item.videoUrl === currentVideoUrl;
          });
          
          if (hasSameVideoUrl) {
            console.log('普通模式：检测到相同视频URL的记录，跳过重复提交');
            needSubmit = false;
          }
        }
        
        if (needSubmit) {
          console.log('普通模式：提交答题记录到数据库');
        await axios.post(
          `${API_BASE_URL}/api/ai-interview/submit-answer`,
          {
            sessionId,
            questionId: isFollowup ? null : aiQuestions[current]?.id,
            question: isFollowup ? followup : aiQuestions[current]?.question || '',
            answerText: asrText,
            videoUrl: videoUrlQiniu, // 七牛云公网视频URL
            aiFeedback: comment,
            aiFollowup: appendMode ? nextFollowup : null,
            poseJson: pose ? JSON.stringify(pose) : null,
            expressionJson: expression ? JSON.stringify(expression) : null,
              evaluationJson: evaluation ? JSON.stringify(evaluation) : JSON.stringify({ errorMessage: "解析超时" }),
          },
          { headers: { userId, token } }
        );
        }
      } catch (e) {
        console.error('保存答题记录失败', e);
      }
      // 虚拟人播报点评
      await interativeRef.current.writeText('AI点评：' + comment, { tts: defaultTTS });
      if (interativeRef.current?.player?.resume) {
        interativeRef.current.player.resume();
      }
      // 如果有追问，播报追问，进入追问流程
      if (appendMode && nextFollowup) {
        setTimeout(async () => {
          setFollowup(nextFollowup);
          setIsFollowup(true);
          setInputText('');
          setSubtitle('');
          await interativeRef.current.writeText('追问：' + nextFollowup, { tts: defaultTTS });
          setAnswering(false);
          setShowVideoModal(false);
          setVideoUrl(null);
          setVideoBlob(null);
          // 这里不再直接解除玻璃板和自动录制，交给 frame_stop 事件
          setPendingAutoRecord(true);
        }, 2000);
      } else {
        // 没有追问，进入下一题或结束
        setTimeout(() => {
          setIsFollowup(false);
          setFollowup('');
          setShowVideoModal(false);
          setVideoUrl(null);
          setVideoBlob(null);
          if (current < aiQuestions.length - 1) {
            setCurrent(current + 1);
            setAnswering(false);
            setInputText('');
            setSubtitle('');
            speakQuestion(aiQuestions[current + 1]?.question || '');
            // 这里不再直接解除玻璃板和自动录制，交给 frame_stop 事件
            setPendingAutoRecord(true);
          } else {
            // 修改：不再直接显示报告页，而是让虚拟人播报结束语
            setSubtitle('面试题目已全部完成！');
            setAnswering(true);
            closeCamera();
            // 新增：面试完成时，调用后端finish-session接口
            if (sessionId) {
              const userId = localStorage.getItem('userId') || 'test-user';
              const token = localStorage.getItem('token') || 'test-token';
              axios.post(`${API_BASE_URL}/api/ai-interview/finish-session`, { sessionId }, { headers: { userId, token } });
            }
            
            // 新增：让虚拟人播报提示语
            setTimeout(async () => {
              try {
                await interativeRef.current.writeText('面试已全部结束！您可以点击下方"生成报告"按钮查看您的面试表现分析报告。', { tts: defaultTTS });
                // 在虚拟人播报完后显示按钮
                // 使用frame_stop事件来确保播报完成后再显示按钮
                const handleFrameStop = () => {
                  setShowGenerateReportButton(true);
                  if (interativeRef.current && interativeRef.current.off) {
                    interativeRef.current.off('frame_stop', handleFrameStop);
                  }
                };
                
                if (interativeRef.current && interativeRef.current.on) {
                  interativeRef.current.on('frame_stop', handleFrameStop);
                }
              } catch (e) {
                console.error('播报结束语失败:', e);
                // 出错时也显示按钮
                setShowGenerateReportButton(true);
              }
            }, 1000);
          }
        }, 2000);
      }
      setGlobalLoading(false);
    } catch (error) {
      console.error('视频作答失败:', error);
      setAnswering(false);
      setIsWaitingAIFeedback(false);
      setIsFrozen(false);
      setGlobalLoading(false);
      message.error('视频作答失败，请重试或检查网络连接');
    }
  }

  // 用户提交答案
  const handleSubmit = async () => {
    if (!inputText.trim() || !interativeRef.current) return;
    setAnswering(true);
    setSubtitle('');
    setGlobalLoading(true);
    try {
      const q: string = isFollowup ? followup : aiQuestions[current]?.question || '';
      const qid: number | null = isFollowup ? null : aiQuestions[current]?.id;
      // 1. 请求AI点评与追问，带上questionId
      const aiRes: any = await axios.post(`${API_BASE_URL}/api/interview/ai-feedback`, {
        question: q,
        answer: inputText,
        appendMode,
        questionId: qid
      }, { headers: { userId: localStorage.getItem('userId') || 'test-user', token: localStorage.getItem('token') || 'test-token' } });
      const data = aiRes.data.data || {};
      const score = data.score;
      const covered_points = data.covered_points;
      const missed_points = data.missed_points;
      const comment = data.comment;
      const advice = data.advice;
      const followupVal = data.followup;
      // 2. 虚拟人播报点评
      await interativeRef.current.writeText('AI点评：' + comment, { tts: defaultTTS });
      if (interativeRef.current?.player?.resume) {
        interativeRef.current.player.resume();
      }
      // 3. 追加模式下，追问内容追加到当前题目的followups
      setAllResults(prev => {
        const results = [...prev];
        if (isFollowup && results.length > 0) {
          const last = results[results.length - 1];
          if (!last.followups) last.followups = [];
          last.followups.push({ question: q, answer: inputText, comment, score, covered_points, missed_points, advice });
          return results;
        } else {
          return [
            ...results,
            { question: q, asrText: inputText, comment, score, covered_points, missed_points, advice, followups: [] }
          ];
        }
      });
      // 4. 追问/下一题逻辑修正
      if (followupVal) {
        // 有追问，进入追问流程，停留在当前题
        setTimeout(async () => {
          setFollowup(followupVal);
          setIsFollowup(true);
          setInputText('');
          setSubtitle('');
          await interativeRef.current.writeText('追问：' + followupVal, { tts: defaultTTS });
          setAnswering(false);
        }, 2000);
      } else {
        // 没有追问，进入下一题或结束
        setTimeout(() => {
          setIsFollowup(false);
          setFollowup('');
          if (current < aiQuestions.length - 1) {
            setCurrent(current + 1);
            setAnswering(false);
            setInputText('');
            setSubtitle('');
            speakQuestion(aiQuestions[current + 1]?.question || '');
          } else {
            // 修改：不再直接显示报告页，而是让虚拟人播报结束语
            setSubtitle('面试题目已全部完成！');
            setAnswering(true);
            
            // 新增：让虚拟人播报提示语
            setTimeout(async () => {
              try {
                await interativeRef.current.writeText('面试已全部结束！您可以点击下方"生成报告"按钮查看您的面试表现分析报告。', { tts: defaultTTS });
                // 在虚拟人播报完后显示按钮
                // 使用frame_stop事件来确保播报完成后再显示按钮
                const handleFrameStop = () => {
                  setShowGenerateReportButton(true);
                  if (interativeRef.current && interativeRef.current.off) {
                    interativeRef.current.off('frame_stop', handleFrameStop);
                  }
                };
                
                if (interativeRef.current && interativeRef.current.on) {
                  interativeRef.current.on('frame_stop', handleFrameStop);
                }
              } catch (e) {
                console.error('播报结束语失败:', e);
                // 出错时也显示按钮
                setShowGenerateReportButton(true);
              }
            }, 1000);
          }
        }, 2000);
      }
      setGlobalLoading(false);
    } catch (error) {
      setAnswering(false);
      setGlobalLoading(false);
      message.error('提交答案失败，请重试或检查网络连接');
    }
  }

  // 跳过追问，进入下一题或直接结束面试
  const handleSkipFollowup = () => {
    setIsFollowup(false)
    setFollowup('')
    if (current < aiQuestions.length - 1) {
      // 还有下一题，进入下一题
      setCurrent(current + 1)
      setAnswering(false)
      setInputText('')
      setSubtitle('')
      speakQuestion(aiQuestions[current + 1]?.question || '')
      // 如果视频模式开启，重置用户准备状态
      if (isVideoMode) {
        setUserReady(false);
      }
    } else {
      // 修改：不再直接进入报告页，而是让虚拟人播报结束语
      setSubtitle('面试题目已全部完成！');
      setAnswering(true);
      closeCamera();
      // 结束面试会话
      if (sessionId) {
        const userId = localStorage.getItem('userId') || 'test-user';
        const token = localStorage.getItem('token') || 'test-token';
        try {
          axios.post(`${API_BASE_URL}/api/ai-interview/finish-session`, { sessionId }, { headers: { userId, token } });
        } catch (e) {
          console.error('结束会话失败', e);
        }
      }
      
      // 新增：让虚拟人播报提示语
      setTimeout(async () => {
        try {
          await interativeRef.current.writeText('面试已全部结束！您可以点击下方"生成报告"按钮查看您的面试表现分析报告。', { tts: defaultTTS });
          // 在虚拟人播报完后显示按钮
          // 使用frame_stop事件来确保播报完成后再显示按钮
          const handleFrameStop = () => {
            setShowGenerateReportButton(true);
            if (interativeRef.current && interativeRef.current.off) {
              interativeRef.current.off('frame_stop', handleFrameStop);
            }
          };
          
          if (interativeRef.current && interativeRef.current.on) {
            interativeRef.current.on('frame_stop', handleFrameStop);
          }
        } catch (e) {
          console.error('播报结束语失败:', e);
          // 出错时也显示按钮
          setShowGenerateReportButton(true);
        }
      }, 1000);
    }
  }

  // 能力聚合函数
  function getAvgScore(key: string) {
    const valid = allResults.filter(r => r.pose && typeof r.pose[key] === 'number');
    if (valid.length === 0) return 0;
    return valid.reduce((sum, r) => sum + r.pose[key], 0) / valid.length;
  }
  function getAvgExpScore(key: string) {
    const valid = allResults.filter(r => r.expression && typeof r.expression[key] === 'number');
    if (valid.length === 0) return 0;
    return valid.reduce((sum, r) => sum + r.expression[key], 0) / valid.length;
  }
  // 雷达图数据
  const radarKeys = ['lean_score', 'posture_straight', 'head_tilt', 'hands_visible', 'eye_focus', 'shoulder_twist', 'hand_position', 'hand_activity'];
  const radarData = radarKeys.map(key => Math.round(getAvgScore(key) * 100));
  const radarLabels = radarKeys.map(key => poseLabelMap[key]);
  // 表情主分项
  const expKeys = Object.keys(expressionLabelMap);
  const expData = expKeys.map(key => Math.round(getAvgExpScore(key) * 100));
  // 雷达图option
  const radarOption = {
    tooltip: {},
    radar: {
      indicator: radarLabels.map((name) => ({ name, max: 100 }))
    },
    series: [{
      type: 'radar',
      data: [{ value: radarData, name: '肢体能力' }]
    }]
  };

  // 语音评测平均分计算
  function getAvgEvalScore(key: string) {
    const valid = allResults.filter(r => r.evaluation && typeof r.evaluation[key] === 'number');
    if (valid.length === 0) return '-';
    return Math.round(valid.reduce((sum, r) => sum + r.evaluation[key], 0) / valid.length);
  }
  const avgTotalScore = getAvgEvalScore('totalScore');
  const avgPronunciationScore = getAvgEvalScore('pronunciationScore');
  const avgRhythmScore = getAvgEvalScore('rhythmScore');

  // 修改handleStartInterview，合并接口：只请求一次拿sessionId和题目
  const handleStartInterview = async () => {
    setLoading(true);
    try {
      const userId = localStorage.getItem('userId') || 'test-user';
      const token = localStorage.getItem('token') || 'test-token';
      // 只请求一次，拿sessionId和题目
      const sessionRes = await axios.post(`${API_BASE_URL}/api/ai-interview/start`, {
        type: position,
        scenario,
        difficulty
      }, { headers: { userId, token } });
      const { sessionId, questions } = sessionRes.data.data;
      setSessionId(sessionId);
      setAiQuestions(questions || []);
      setCurrent(0);
      setStarted(true);
    } catch (e) {
      message.error('获取题目或创建面试失败');
    }
    setLoading(false);
  };

  // 所有题目相关逻辑替换为aiQuestions
  const currentQuestion = aiQuestions[current]?.question || '';
  const currentQuestionId = aiQuestions[current]?.id;
  const totalQuestions = aiQuestions.length;

  useEffect(() => {
    if (!started) return;
    const init = async () => {
      try {
        initSDK()
        setApiInfo()
        setGlobalParams()
        await startAvatar()
        // 首题自动播报
        await speakQuestion(currentQuestion)
      } catch (error) {
        console.error('初始化失败:', error)
      }
    }
    init()
    return () => {
      stopAvatar()
    }
  }, [started])

  // 2. 面试结束后获取报告数据
  useEffect(() => {
    if (showReport && sessionId) {
      const userId = localStorage.getItem('userId') || 'test-user';
      const token = localStorage.getItem('token') || 'test-token';
      axios.get(`${API_BASE_URL}/api/ai-interview/report`, {
        params: { sessionId },
        headers: { userId, token }
      }).then(res => {
        setReportData(res.data.data || {});
        // 同时更新 aiReport 状态
        setAiReport({
          advantages: res.data.data.advantages,
          disadvantages: res.data.data.disadvantages,
          advice: res.data.data.advice,
          totalScore: res.data.data.totalScore,
          abilities: res.data.data.abilities,
          recommendations: res.data.data.recommendations || []
        });
      }).catch(() => {
        setReportData(null);
        setAiReport({ 
          advantages: 'AI分析暂不可用', 
          disadvantages: '', 
          advice: '',
          totalScore: 0,
          abilities: {},
          recommendations: [] 
        });
      });
    }
  }, [showReport, sessionId]);

  // 新增：页面加载时获取题型选项
  useEffect(() => {
    const userId = localStorage.getItem('userId') || 'test-user';
    const token = localStorage.getItem('token') || 'test-token';
    axios.get(`${API_BASE_URL}/api/ai-interview/question-options`, {
      headers: { userId, token }
    }).then(res => {
      setTypeOptions(Array.from(res.data.data.types || []));
    });
  }, []);

  // 选择题型后获取场景
  useEffect(() => {
    if (!position) return;
    const userId = localStorage.getItem('userId') || 'test-user';
    const token = localStorage.getItem('token') || 'test-token';
    axios.get(`${API_BASE_URL}/api/ai-interview/question-options`, {
      params: { type: position },
      headers: { userId, token }
    }).then(res => {
      setScenarioOptions(Array.from(res.data.data.scenarios || []));
    });
  }, [position]);

  // 选择场景后获取难度
  useEffect(() => {
    if (!position || !scenario) return;
    const userId = localStorage.getItem('userId') || 'test-user';
    const token = localStorage.getItem('token') || 'test-token';
    axios.get(`${API_BASE_URL}/api/ai-interview/question-options`, {
      params: { type: position, scenario },
      headers: { userId, token }
    }).then(res => {
      setDifficultyOptions(Array.from(res.data.data.difficulties || []));
    });
  }, [position, scenario]);

  return (
    <div style={{ 
      display: 'flex', 
      flexDirection: 'column', 
      minHeight: '100vh', 
      background: THEME.light, 
      color: THEME.text 
    }}>
      {/* 隐私声明弹窗 */}
      {showPrivacy && (
        <div style={{
          position: 'fixed', 
          left: 0, 
          top: 0, 
          width: '100vw', 
          height: '100vh', 
          zIndex: 20000,
          background: 'rgba(26,31,54,0.85)', 
          display: 'flex', 
          alignItems: 'center', 
          justifyContent: 'center'
        }}>
          <div style={{
            background: '#fff', 
            borderRadius: 16, 
            padding: 36, 
            maxWidth: 520, 
            color: THEME.text, 
            boxShadow: THEME.shadow
          }}>
            <h2 style={{ color: THEME.primary, fontWeight: 700, fontSize: 26, marginBottom: 18 }}>隐私声明 & 数据采集指引</h2>
            <div style={{ fontSize: 16, lineHeight: 1.8, marginBottom: 24 }}>
              本系统会采集您的视频、音频、作答文本等数据，仅用于AI面试能力分析与反馈，不会用于其他用途。所有数据均严格保密，赛后可申请删除。<br />
              <b>请勿上传涉及个人敏感信息的内容。</b><br />
              使用本系统即代表您同意本声明。
            </div>
            <button onClick={() => setShowPrivacy(false)} style={{
              ...buttonStyle, 
              width: '100%',
              marginRight: 0
            }}>我已知晓并同意</button>
          </div>
        </div>
      )}
      
      {/* 全局loading动画 */}
      {globalLoading && (
        <div style={{
          position: 'fixed', 
          left: 0, 
          top: 0, 
          width: '100vw', 
          height: '100vh', 
          zIndex: 10000,
          background: 'rgba(255,255,255,0.8)', 
          display: 'flex', 
          alignItems: 'center', 
          justifyContent: 'center', 
          flexDirection: 'column'
        }}>
          <div style={{
            width: 60, 
            height: 60, 
            border: `4px solid ${THEME.primary}`, 
            borderTop: '4px solid transparent',
            borderRadius: '50%', 
            animation: 'spin 1s linear infinite'
          }} />
          <div style={{ color: THEME.primary, fontSize: 18, marginTop: 24, fontWeight: 600 }}>
            AI正在分析，请耐心等待...
          </div>
          <style>{`@keyframes spin { 100% { transform: rotate(360deg); } }`}</style>
        </div>
      )}
      
      {/* 顶部导航栏 */}
      <header style={{
        width: '100%',
        background: '#fff',
        color: THEME.text,
        padding: '16px 0',
        boxShadow: '0 2px 8px rgba(0,0,0,0.1)',
        marginBottom: 30
      }}>
        <div style={{ maxWidth: 1200, margin: '0 auto', padding: '0 24px', display: 'flex', alignItems: 'center' }}>
          <h1 style={{ fontSize: 24, fontWeight: 700, margin: 0 }}>
            <span style={{ color: THEME.primary }}>AI</span> 模拟面试系统
          </h1>
          <div style={{ marginLeft: 24, fontSize: 16, color: THEME.textLight }}>提升面试表现，获取专业反馈</div>
      </div>
      </header>
      
      <div style={{ maxWidth: 1200, margin: '0 auto', padding: '0 24px', width: '100%' }}>
        {!started ? (
          /* 面试准备界面 */
          <div style={{ maxWidth: 800, margin: '40px auto' }}>
            <div style={{
              background: '#fff',
              borderRadius: 16,
              padding: 32,
              boxShadow: THEME.shadow,
              marginBottom: 32
            }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 24 }}>
                <h2 style={{ fontSize: 24, fontWeight: 700, margin: 0, color: THEME.text }}>定制您的模拟面试</h2>
                
                {/* 体验提示图标 */}
                <div 
                  style={{ 
                    display: 'inline-flex',
                    alignItems: 'center', 
                    color: THEME.primary, 
                    cursor: 'pointer',
                    fontSize: 14,
                    fontWeight: 600,
                  }}
                  onClick={() => alert("模拟面试系统提供两种模式：\n\n标准模式：全面分析您的表情、肢体语言和语音，但处理时间较长\n快速模式：立即获得AI点评，语音评测在后台异步处理\n\n请在网络环境良好的情况下使用，体验效果更佳。")}
                >
                  <span style={{
                    width: 20, 
                    height: 20,
                    borderRadius: '50%',
                    background: 'rgba(62, 123, 250, 0.1)',
                    display: 'inline-flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    marginRight: 6,
                    fontSize: 12
                  }}>?</span>
                  使用帮助
                </div>
              </div>
              
              <div style={{ marginBottom: 32 }}>
                <h3 style={{ fontSize: 17, fontWeight: 600, color: '#333', marginBottom: 20, borderBottom: '1px solid #eee', paddingBottom: 10 }}>自定义面试配置</h3>
                
                {/* 选择步骤指示器 */}
                <div style={{ 
                  display: 'flex', 
                  marginBottom: 24, 
                  position: 'relative',
                  padding: '10px 5px',
                  background: 'rgba(245,247,250,0.8)',
                  borderRadius: 18,
                  border: '1px solid rgba(230,235,240,0.8)'
                }}>
                  <div style={{ 
                    width: '100%', 
                    height: 3, 
                    background: '#f0f0f0', 
                    position: 'absolute', 
                    top: 26,
                    zIndex: 1 
                  }}></div>
                  
                  {/* 第一步：类型 */}
                  <div style={{ 
                    flex: 1, 
                    display: 'flex', 
                    flexDirection: 'column', 
                    alignItems: 'center',
                    position: 'relative',
                    zIndex: 2
                  }}>
                    <div style={{ 
                      width: 35, 
                      height: 35, 
                      borderRadius: '50%', 
                      background: position ? THEME.gradient : '#f0f0f0',
                      display: 'flex', 
                      alignItems: 'center', 
                      justifyContent: 'center',
                      color: position ? '#fff' : '#999',
                      fontWeight: 600,
                      marginBottom: 8,
                      transition: 'all 0.3s ease',
                      boxShadow: position ? '0 2px 10px rgba(62,123,250,0.3)' : 'none'
                    }}>1</div>
                    <div style={{ 
                      fontSize: 13, 
                      color: position ? THEME.primary : '#999',
                      fontWeight: position ? 600 : 400,
                      transition: 'all 0.3s ease'
                    }}>选择类型</div>
                  </div>
                  
                  {/* 第二步：场景 */}
                  <div style={{ 
                    flex: 1, 
                    display: 'flex', 
                    flexDirection: 'column', 
                    alignItems: 'center',
                    position: 'relative',
                    zIndex: 2
                  }}>
                    <div style={{ 
                      width: 35, 
                      height: 35, 
                      borderRadius: '50%', 
                      background: scenario ? THEME.gradient : '#f0f0f0',
                      display: 'flex', 
                      alignItems: 'center', 
                      justifyContent: 'center',
                      color: scenario ? '#fff' : '#999',
                      fontWeight: 600,
                      marginBottom: 8,
                      transition: 'all 0.3s ease',
                      boxShadow: scenario ? '0 2px 10px rgba(62,123,250,0.3)' : 'none',
                      opacity: position ? 1 : 0.6
                    }}>2</div>
                    <div style={{ 
                      fontSize: 13, 
                      color: scenario ? THEME.primary : '#999',
                      fontWeight: scenario ? 600 : 400,
                      transition: 'all 0.3s ease',
                      opacity: position ? 1 : 0.6
                    }}>选择场景</div>
                  </div>
                  
                  {/* 第三步：难度 */}
                  <div style={{ 
                    flex: 1, 
                    display: 'flex', 
                    flexDirection: 'column', 
                    alignItems: 'center',
                    position: 'relative',
                    zIndex: 2
                  }}>
                    <div style={{ 
                      width: 35, 
                      height: 35, 
                      borderRadius: '50%', 
                      background: difficulty ? THEME.gradient : '#f0f0f0',
                      display: 'flex', 
                      alignItems: 'center', 
                      justifyContent: 'center',
                      color: difficulty ? '#fff' : '#999',
                      fontWeight: 600,
                      marginBottom: 8,
                      transition: 'all 0.3s ease',
                      boxShadow: difficulty ? '0 2px 10px rgba(62,123,250,0.3)' : 'none',
                      opacity: (position && scenario) ? 1 : 0.6
                    }}>3</div>
                    <div style={{ 
                      fontSize: 13, 
                      color: difficulty ? THEME.primary : '#999',
                      fontWeight: difficulty ? 600 : 400,
                      transition: 'all 0.3s ease',
                      opacity: (position && scenario) ? 1 : 0.6
                    }}>选择难度</div>
                  </div>
                </div>
                
                {/* 类型选择卡片 */}
                <div style={{ marginBottom: 24 }}>
                  <div style={{ fontSize: 15, fontWeight: 600, marginBottom: 12, display: 'flex', alignItems: 'center' }}>
                    <div style={{ 
                      width: 24, 
                      height: 24, 
                      borderRadius: '50%', 
                      background: THEME.primary,
                      color: '#fff',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      marginRight: 8,
                      fontSize: 14,
                      fontWeight: 700
                    }}>1</div>
                    面试类型
                  </div>
                  
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: 12 }}>
                    {typeOptions.map(opt => (
                      <div
                        key={opt}
                        onClick={() => setPosition(opt)}
                        style={{
                          padding: '16px',
                          borderRadius: 10,
                          border: `2px solid ${position === opt ? THEME.primary : '#e0e6ed'}`,
                          background: position === opt ? 'rgba(62,123,250,0.05)' : '#fff',
                          cursor: 'pointer',
                          minWidth: 140,
                          textAlign: 'center',
                          color: position === opt ? THEME.primary : THEME.text,
                          fontWeight: position === opt ? 600 : 400,
                          boxShadow: position === opt ? '0 2px 8px rgba(62,123,250,0.15)' : 'none',
                          transition: 'all 0.2s ease',
                          display: 'flex',
                          flexDirection: 'column',
                          alignItems: 'center',
                          gap: 10
                        }}
                      >
                        {/* 类型图标 */}
                        <div style={{ 
                          width: 60, 
                          height: 60, 
                          display: 'flex', 
                          alignItems: 'center', 
                          justifyContent: 'center',
                          borderRadius: '50%',
                          background: position === opt ? 'rgba(62,123,250,0.1)' : 'rgba(240,240,240,0.5)',
                          fontSize: 24,
                          marginBottom: 5,
                          color: position === opt ? THEME.primary : '#666'
                        }}>
                          {opt === 'technical' ? '🖥️' : 
                           opt === 'behavioral' ? '🧠' : 
                           opt === 'comprehensive' ? '🔄' : 
                           opt === 'leadership' ? '👑' : 
                           opt === 'project' ? '📊' :
                           opt === 'general' ? '🌐' : '💼'}
                        </div>
                        <div style={{ fontWeight: 600 }}>{typeLabelMap[opt] || opt}</div>
                        <div style={{ 
                          fontSize: 12, 
                          color: '#8492A6',
                          fontWeight: 400
                        }}>
                          {opt === 'technical' ? '技术能力评估' : 
                           opt === 'behavioral' ? '行为表现分析' : 
                           opt === 'comprehensive' ? '综合能力考核' : 
                           opt === 'leadership' ? '领导力测评' : 
                           opt === 'project' ? '项目管理技能' :
                           opt === 'general' ? '通用面试能力' : '职业素养评估'}
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
                
                {/* 场景选择卡片 */}
                <div style={{ 
                  marginBottom: 24, 
                  opacity: position ? 1 : 0.6,
                  pointerEvents: position ? 'auto' : 'none'
                }}>
                  <div style={{ fontSize: 15, fontWeight: 600, marginBottom: 12, display: 'flex', alignItems: 'center' }}>
                    <div style={{ 
                      width: 24, 
                      height: 24, 
                      borderRadius: '50%', 
                      background: THEME.secondary,
                      color: '#fff',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      marginRight: 8,
                      fontSize: 14,
                      fontWeight: 700
                    }}>2</div>
                    岗位/场景
                  </div>
                  
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: 12 }}>
                    {scenarioOptions.map(opt => (
                      <div
                        key={opt}
                        onClick={() => setScenario(opt)}
                        style={{
                          padding: '16px',
                          borderRadius: 10,
                          border: `2px solid ${scenario === opt ? THEME.secondary : '#e0e6ed'}`,
                          background: scenario === opt ? 'rgba(0,196,180,0.05)' : '#fff',
                          cursor: 'pointer',
                          minWidth: 120,
                          textAlign: 'center',
                          color: scenario === opt ? THEME.secondary : THEME.text,
                          fontWeight: scenario === opt ? 600 : 400,
                          boxShadow: scenario === opt ? '0 2px 8px rgba(0,196,180,0.15)' : 'none',
                          transition: 'all 0.2s ease',
                          display: 'flex',
                          flexDirection: 'column',
                          alignItems: 'center',
                          gap: 8
                        }}
                      >
                        {/* 场景图标 */}
                        <div style={{ 
                          width: 50, 
                          height: 50, 
                          display: 'flex', 
                          alignItems: 'center', 
                          justifyContent: 'center',
                          borderRadius: '50%',
                          background: scenario === opt ? 'rgba(0,196,180,0.1)' : 'rgba(240,240,240,0.5)',
                          fontSize: 22,
                          marginBottom: 4,
                          color: scenario === opt ? THEME.secondary : '#666'
                        }}>
                          {opt === 'backend' ? '⚙️' : 
                           opt === 'frontend' ? '🎨' : 
                           opt === 'ai' ? '🧩' : 
                           opt === 'leadership' ? '👥' : 
                           opt === 'project' ? '📈' :
                           opt === 'general' ? '📝' : 
                           opt === 'team' ? '🤝' : '💻'}
                        </div>
                        <div style={{ fontWeight: 600 }}>{scenarioLabelMap[opt] || opt}</div>
                        <div style={{ 
                          fontSize: 12, 
                          color: '#8492A6',
                          fontWeight: 400,
                          marginTop: -2
                        }}>
                          {opt === 'backend' ? '服务端开发技能' : 
                           opt === 'frontend' ? '前端交互设计' : 
                           opt === 'ai' ? '人工智能算法' : 
                           opt === 'leadership' ? '团队管理能力' : 
                           opt === 'project' ? '项目协调组织' :
                           opt === 'general' ? '通用基础素养' : 
                           opt === 'team' ? '团队协作技能' : '专业方向知识'}
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
                
                {/* 难度选择卡片 */}
                <div style={{ 
                  marginBottom: 16, 
                  opacity: (position && scenario) ? 1 : 0.6,
                  pointerEvents: (position && scenario) ? 'auto' : 'none'
                }}>
                  <div style={{ fontSize: 15, fontWeight: 600, marginBottom: 12, display: 'flex', alignItems: 'center' }}>
                    <div style={{ 
                      width: 24, 
                      height: 24, 
                      borderRadius: '50%', 
                      background: '#FF5252',
                      color: '#fff',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      marginRight: 8,
                      fontSize: 14,
                      fontWeight: 700
                    }}>3</div>
                    难度级别
                  </div>
                  
                  <div style={{ display: 'flex', gap: 12 }}>
                    {difficultyOptions.map(opt => (
                      <div
                        key={opt}
                        onClick={() => setDifficulty(opt)}
                        style={{
                          flex: 1,
                          padding: '20px 12px',
                          borderRadius: 10,
                          border: `2px solid ${difficulty === opt ? (opt === 'easy' ? '#13CE66' : opt === 'medium' ? '#FFBA00' : '#FF5252') : '#e0e6ed'}`,
                          background: difficulty === opt ? (opt === 'easy' ? 'rgba(19,206,102,0.05)' : opt === 'medium' ? 'rgba(255,186,0,0.05)' : 'rgba(255,82,82,0.05)') : '#fff',
                          cursor: 'pointer',
                          textAlign: 'center',
                          color: difficulty === opt ? (opt === 'easy' ? '#13CE66' : opt === 'medium' ? '#FFBA00' : '#FF5252') : THEME.text,
                          fontWeight: difficulty === opt ? 600 : 400,
                          display: 'flex',
                          flexDirection: 'column',
                          alignItems: 'center',
                          gap: 10,
                          transition: 'all 0.2s ease',
                          position: 'relative',
                          overflow: 'hidden'
                        }}
                      >
                        {/* 背景图案 */}
                        <div style={{
                          position: 'absolute',
                          right: -20,
                          bottom: -20,
                          width: 100,
                          height: 100,
                          opacity: 0.05,
                          backgroundImage: `radial-gradient(circle, ${
                            opt === 'easy' ? '#13CE66' : opt === 'medium' ? '#FFBA00' : '#FF5252'
                          } 0%, transparent 70%)`,
                          zIndex: 0
                        }} />
                        
                        {/* 难度图标 */}
                        <div style={{ 
                          width: 60, 
                          height: 60, 
                          display: 'flex', 
                          alignItems: 'center', 
                          justifyContent: 'center',
                          borderRadius: '50%',
                          background: difficulty === opt ? 
                            (opt === 'easy' ? 'rgba(19,206,102,0.1)' : 
                             opt === 'medium' ? 'rgba(255,186,0,0.1)' : 
                             'rgba(255,82,82,0.1)') : 
                            'rgba(240,240,240,0.5)',
                          fontSize: 26,
                          marginBottom: 4,
                          position: 'relative',
                          zIndex: 1,
                          boxShadow: difficulty === opt ? 
                            `0 4px 12px ${opt === 'easy' ? 'rgba(19,206,102,0.2)' : 
                             opt === 'medium' ? 'rgba(255,186,0,0.2)' : 
                             'rgba(255,82,82,0.2)'}` : 'none'
                        }}>
                          {opt === 'easy' ? '🟢' : opt === 'medium' ? '🟠' : '🔴'}
                        </div>
                        <div style={{ 
                          fontWeight: 600, 
                          fontSize: 16,
                          position: 'relative',
                          zIndex: 1
                        }}>
                          {difficultyLabelMap[opt] || opt}
                        </div>
                        <div style={{ 
                          fontSize: 12, 
                          color: difficulty === opt ? 
                            (opt === 'easy' ? '#13CE66' : 
                             opt === 'medium' ? '#FFBA00' : 
                             '#FF5252') : '#8492A6',
                          position: 'relative',
                          zIndex: 1
                        }}>
                          {opt === 'easy' ? '初级面试' : opt === 'medium' ? '中级面试' : '高级面试'}
                        </div>
                        
                        {/* 难度描述 */}
                        <div style={{ 
                          fontSize: 12, 
                          color: '#8492A6',
                          marginTop: 4,
                          position: 'relative',
                          zIndex: 1
                        }}>
                          {opt === 'easy' ? '基础概念和入门技能' : 
                           opt === 'medium' ? '进阶知识和实际应用' : 
                           '专家级知识和深度思考'}
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
              
              <div style={{ marginTop: 32 }}>
                <label style={{ 
                  display: 'flex', 
                  alignItems: 'center', 
                  fontSize: 16, 
                  cursor: 'pointer',
                  marginBottom: 16
                }}>
                  <input 
                    type="checkbox" 
                    checked={fastMode} 
                    onChange={e => setFastMode(e.target.checked)} 
                    style={{ marginRight: 12, transform: 'scale(1.2)' }} 
                  />
                  <div>
                    <span style={{ fontWeight: 600, color: THEME.primary }}>快速模式</span>
                    <span style={{ color: THEME.textLight, marginLeft: 8, fontSize: 14 }}>立即显示AI反馈（推荐）</span>
                  </div>
                </label>
                
                {/* 添加模式说明卡片 */}
                <div style={{ 
                  background: 'rgba(62, 123, 250, 0.05)', 
                  borderRadius: 12,
                  padding: 16,
                  marginBottom: 24,
                  fontSize: 14,
                  color: THEME.text,
                  lineHeight: 1.6
                }}>
                  <div style={{ 
                    display: 'flex', 
                    alignItems: 'center', 
                    marginBottom: 8,
                    color: THEME.primary,
                    fontWeight: 600
                  }}>
                    <span style={{ 
                      width: 20, 
                      height: 20, 
                      borderRadius: '50%', 
                      background: 'rgba(62, 123, 250, 0.1)',
                      display: 'inline-flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      marginRight: 8,
                      fontSize: 12
                    }}>i</span>
                    模式说明
                  </div>
                  
                  <div style={{ display: 'flex', gap: 16, marginBottom: 8 }}>
                    <div style={{ flex: 1 }}>
                      <strong>快速模式</strong>（默认推荐）
                      <ul style={{ margin: '4px 0 0 0', paddingLeft: 20 }}>
                        <li>立即获取AI点评结果</li>
                        <li>语音评测在后台处理</li>
                        <li>适合大多数场景使用</li>
                      </ul>
                    </div>
                    
                    <div style={{ flex: 1, paddingRight: 16 }}>
                      <strong>实时分析模式</strong>
                      <ul style={{ margin: '4px 0 0 0', paddingLeft: 20 }}>
                        <li>实时分析表情和肢体语言</li>
                        <li>提供更全面的评测结果</li>
                        <li>处理时间稍长（约10-20秒）</li>
                      </ul>
                    </div>
                  </div>
                  <div style={{ fontSize: 13, color: THEME.textLight }}>
                    提示：默认启用快速模式，如需实时分析表情和肢体语言数据，请取消勾选快速模式。
                  </div>
                </div>
                
                <button 
                  onClick={handleStartInterview} 
                  disabled={!position || !scenario || !difficulty || loading}
                  style={{
                    ...buttonStyle,
                    width: '100%',
                    padding: '14px 24px',
                    fontSize: 18,
                    opacity: (!position || !scenario || !difficulty || loading) ? 0.6 : 1,
                    cursor: (!position || !scenario || !difficulty || loading) ? 'not-allowed' : 'pointer',
                    marginRight: 0
                  }}
                >
                  {loading ? '正在准备面试...' : '开始模拟面试'}
                </button>
              </div>
            </div>
            
            <div style={{ background: '#fff', borderRadius: 16, padding: 24, boxShadow: THEME.shadow }}>
              <h3 style={{ fontSize: 18, fontWeight: 600, marginBottom: 16, color: THEME.primary }}>模拟面试功能说明</h3>
              <ul style={{ listStyle: 'none', padding: 0, margin: 0 }}>
                <li style={{ display: 'flex', alignItems: 'flex-start', marginBottom: 12 }}>
                  <div style={{ 
                    width: 24, 
                    height: 24, 
                    borderRadius: '50%', 
                    background: THEME.primary, 
                    color: '#fff', 
                    display: 'flex', 
                    alignItems: 'center', 
                    justifyContent: 'center',
                    marginRight: 12,
                    flexShrink: 0
                  }}>1</div>
                  <div>支持<strong>视频作答</strong>或<strong>文本作答</strong>，视频作答可全面分析您的表情、语音和肢体语言</div>
                </li>
                <li style={{ display: 'flex', alignItems: 'flex-start', marginBottom: 12 }}>
                  <div style={{ 
                    width: 24, 
                    height: 24, 
                    borderRadius: '50%', 
                    background: THEME.primary, 
                    color: '#fff', 
                    display: 'flex', 
                    alignItems: 'center', 
                    justifyContent: 'center',
                    marginRight: 12,
                    flexShrink: 0
                  }}>2</div>
                  <div>选择<strong>追加模式</strong>可模拟真实面试中的追问环节，测试应变能力</div>
                </li>
                <li style={{ display: 'flex', alignItems: 'flex-start', marginBottom: 12 }}>
                  <div style={{ 
                    width: 24, 
                    height: 24, 
                    borderRadius: '50%', 
                    background: THEME.primary, 
                    color: '#fff', 
                    display: 'flex', 
                    alignItems: 'center', 
                    justifyContent: 'center',
                    marginRight: 12,
                    flexShrink: 0
                  }}>3</div>
                  <div>面试结束后获取<strong>专业AI点评</strong>和<strong>能力分析报告</strong>，提供针对性改进建议</div>
                </li>
                <li style={{ display: 'flex', alignItems: 'flex-start' }}>
                  <div style={{ 
                    width: 24, 
                    height: 24, 
                    borderRadius: '50%', 
                    background: THEME.primary, 
                    color: '#fff', 
                    display: 'flex', 
                    alignItems: 'center', 
                    justifyContent: 'center',
                    marginRight: 12,
                    flexShrink: 0
                  }}>4</div>
                  <div>
                    <strong>模式说明：</strong><br/>
                    · 快速模式（默认）- 立即获取AI点评，语音和视频分析在后台处理<br/>
                    · 实时分析模式 - 全面分析表情和肢体语言，处理时间约10-20秒
                  </div>
                </li>
              </ul>
            </div>
          </div>
        ) : null}
        
        {/* 以下是面试进行中的内容，先保留原来的，后面再修改 */}
        {started && !showReport && (
          <div className="interview-session" style={{ display: 'flex', flexWrap: 'wrap', gap: 24 }}>
            {/* 提前结束按钮 */}
        {!showReport && started && (
          <button
            onClick={async () => {
              if (allResults.length === 0) {
                  message.warning('请至少完成一道题目');
                return;
              }
              try {
              stopAvatar();
              } catch (e) {
                console.error('停止虚拟人失败', e);
              }
              if (sessionId) {
                const userId = localStorage.getItem('userId') || 'test-user';
                const token = localStorage.getItem('token') || 'test-token';
                try {
                await axios.post(`${API_BASE_URL}/api/ai-interview/finish-session`, { sessionId }, { headers: { userId, token } });
                } catch (e) {
                  console.error('结束会话失败', e);
              }
              }
              closeCamera();
              setShowReport(true);
            }}
            style={{
                  position: 'fixed',
                  right: 24,
                  top: 80,
                  zIndex: 100,
                  background: THEME.error,
              color: '#fff',
                  padding: '8px 16px',
              borderRadius: 8,
                  border: 'none',
                  fontSize: 14,
                  fontWeight: 600,
                  cursor: 'pointer',
                  boxShadow: '0 2px 8px rgba(0,0,0,0.2)'
                }}
              >
                提前结束面试
          </button>
        )}
            
            {/* 左侧虚拟人区域 */}
            <div style={{ flex: '0 0 350px' }}>
              <div style={{ position: 'sticky', top: 24 }}>
        <div
          ref={playerContainerRef}
          style={{
                    width: '100%',
                    height: 500,
                    background: '#fff',
                    borderRadius: 16,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
                    boxShadow: THEME.shadow,
                    border: `1px solid ${THEME.border}`,
            position: 'relative',
                    overflow: 'hidden',
                    marginBottom: 16
                  }}
                >
                  {loading && (
                    <div style={{ color: THEME.textLight, fontSize: 18, display: 'flex', alignItems: 'center', justifyContent: 'center', height: '100%', flexDirection: 'column' }}>
                      <div style={{ width: 40, height: 40, border: `3px solid ${THEME.primary}`, borderTopColor: 'transparent', borderRadius: '50%', marginBottom: 16, animation: 'spin 1s linear infinite' }} />
                      虚拟面试官加载中...
        </div>
                  )}
                </div>

                {/* 生成报告按钮 */}
                {showGenerateReportButton && (
                  <div style={{
                    background: '#fff',
                    borderRadius: 12,
                    padding: 16,
                    marginBottom: 16,
                    boxShadow: THEME.shadow,
                    textAlign: 'center'
                  }}>
                    <button
                      onClick={() => {
                        setShowGenerateReportButton(false);
                        setShowReport(true);
                      }}
            style={{
                        padding: '12px 24px',
                        fontSize: 16,
                        fontWeight: 600,
                        borderRadius: 8,
                        background: THEME.gradient,
              color: '#fff',
                        border: 'none',
                        cursor: 'pointer',
                        width: '100%',
                        animation: 'pulse 1.5s infinite'
                      }}
                    >
                      生成面试报告
                    </button>
                    <style>
                      {`@keyframes pulse { 
                        0% { box-shadow: 0 0 5px rgba(62,123,250,0.3); } 
                        50% { box-shadow: 0 0 15px rgba(62,123,250,0.6); } 
                        100% { box-shadow: 0 0 5px rgba(62,123,250,0.3); }
                      }`}
                    </style>
                    <div style={{ fontSize: 13, color: THEME.textLight, marginTop: 8 }}>
                      点击按钮生成您的面试综合评估报告
                    </div>
                  </div>
                )}
                
                {/* 面试进度指示器 */}
              <div style={{
                  padding: 16, 
                  background: '#fff', 
                  borderRadius: 12, 
                  boxShadow: THEME.shadow,
                  marginBottom: 16
                }}>
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 12 }}>
                    <h3 style={{ margin: 0, fontSize: 16, fontWeight: 600 }}>面试进度</h3>
                    <span style={{ color: THEME.primary, fontWeight: 600 }}>{current + 1}/{totalQuestions}</span>
                  </div>
                  <div style={{ height: 8, background: '#f0f0f0', borderRadius: 4, overflow: 'hidden' }}>
                    <div style={{ 
                      height: '100%', 
                      width: `${((current + 1) / totalQuestions) * 100}%`, 
                      background: THEME.gradient,
                      borderRadius: 4,
                      transition: 'width 0.3s ease'
                    }} />
                  </div>
                </div>
                
                {/* 面试模式信息 */}
                <div style={{ 
                  padding: 16, 
                  background: '#fff', 
                  borderRadius: 12, 
                  boxShadow: THEME.shadow
                }}>
                  <h3 style={{ margin: '0 0 12px 0', fontSize: 16, fontWeight: 600 }}>面试信息</h3>
                  <div style={{ fontSize: 14, color: THEME.textLight, marginBottom: 8 }}>
                    <span style={{ color: THEME.text, fontWeight: 500 }}>类型：</span>
                    {typeLabelMap[position] || position}
                  </div>
                  <div style={{ fontSize: 14, color: THEME.textLight, marginBottom: 8 }}>
                    <span style={{ color: THEME.text, fontWeight: 500 }}>场景：</span>
                    {scenarioLabelMap[scenario] || scenario}
                  </div>
                  <div style={{ fontSize: 14, color: THEME.textLight, marginBottom: 8 }}>
                    <span style={{ color: THEME.text, fontWeight: 500 }}>难度：</span>
                    {difficultyLabelMap[difficulty] || difficulty}
                  </div>
                  <div style={{ fontSize: 14, color: THEME.textLight }}>
                    <span style={{ color: THEME.text, fontWeight: 500 }}>模式：</span>
                    {fastMode ? '快速反馈' : '标准评测'}
                  </div>
                </div>
              </div>
            </div>
            
            {/* 中间答题区 */}
            <div style={{ flex: '1 1 500px' }}>
              {/* 题目卡片 */}
              <div style={{ 
                background: '#fff',
                borderRadius: 16,
                padding: 24,
                marginBottom: 24,
                boxShadow: THEME.shadow
              }}>
                <div style={{ 
                  display: 'inline-block',
                  padding: '4px 12px',
                  background: THEME.primary,
                  color: '#fff',
                  borderRadius: 16,
                  fontSize: 14,
                  fontWeight: 600,
                  marginBottom: 16
                }}>
                  {isFollowup ? '追问' : `题目 ${current + 1}`}
                </div>
                <h2 style={{ 
                  margin: '0 0 24px 0',
                fontSize: 20,
                fontWeight: 600,
                  color: THEME.text,
                  lineHeight: 1.4
                }}>
                  {isFollowup ? followup : currentQuestion}
                </h2>
                
                {/* 隐私提示条 - 仅在视频模式显示 */}
                {isVideoMode && (
                  <div style={{
                    background: 'rgba(62, 123, 250, 0.1)',
                    border: '1px solid rgba(62, 123, 250, 0.3)',
                    borderRadius: 8,
                    padding: '12px 16px',
                    fontSize: 14,
                    color: THEME.primary,
                    marginBottom: 20,
                    display: 'flex',
                    alignItems: 'center',
                  }}>
                    <span style={{ marginRight: 8 }}>🔒</span>
                    您的摄像头、麦克风数据将用于AI面试能力分析，仅用于本系统。请勿上传个人敏感信息。
              </div>
            )}
                
                {/* 视频作答区内嵌显示 */}
                {isVideoMode && (
            <div style={{
                    background: '#fff',
                    borderRadius: 12,
                    padding: 24,
              marginBottom: 24,
                    boxShadow: '0 2px 8px rgba(0,0,0,0.05)',
                    border: '1px solid #f0f0f0',
                    textAlign: 'center'
                  }}>
                    <div style={{ position: 'relative', display: 'inline-block', marginBottom: 16 }}>
                      <VideoWithErrorTip 
                        ref={videoPreviewRef} 
                        src={videoUrl} 
                        muted={true} 
                        style={{ 
                          width: 360, 
                          height: 240, 
                          background: '#f5f5f5', 
                          borderRadius: 8, 
                          border: '1px solid #e8e8e8' 
                        }} 
                        controls={!!videoUrl} 
                        autoPlay 
                      />
                      {/* 玻璃板模糊层 */}
                      {isFrozen && (
                        <div style={{
                          position: 'absolute',
                          left: 0, top: 0, right: 0, bottom: 0,
                          background: 'rgba(255,255,255,0.7)',
                          backdropFilter: 'blur(4px)',
                          WebkitBackdropFilter: 'blur(4px)',
                          zIndex: 2,
              display: 'flex',
              alignItems: 'center',
                          justifyContent: 'center',
                          flexDirection: 'column',
                          padding: 20
                        }}>
                          <div style={{ color: THEME.primary, fontSize: 18, fontWeight: 600, marginBottom: 8 }}>
                            AI分析中...
                          </div>
                          <div style={{ fontSize: 14, color: THEME.textLight }}>
                            {fastMode ? 
                              "快速模式：正在后台处理，AI点评即将呈现" : 
                              "实时分析模式：正在综合分析声音、表情和动作，请耐心等待（约10-20秒）"}
                          </div>
                        </div>
                      )}
                    </div>
                    
                    {/* 操作提示 */}
                    {(!videoUrl && !isRecording) && (
                      <div style={{
                        background: 'rgba(62, 123, 250, 0.05)',
                        border: '1px solid rgba(62, 123, 250, 0.1)',
                borderRadius: 8,
                        padding: 12,
                        fontSize: 13,
                        color: THEME.textLight,
                        margin: '0 auto 16px',
                        maxWidth: 360,
                        textAlign: 'left'
                      }}>
                                              <div style={{ fontWeight: 600, color: THEME.primary, marginBottom: 4 }}>操作步骤：</div>
                      1. 点击"我准备好了"按钮开始录制<br/>
                      2. 回答完成后点击"停止录制"<br/>
                      3. 确认回答无误后点击"回答完毕"进行提交
                      <div style={{ 
                        marginTop: 4,
                        fontSize: 12,
                        color: THEME.textLight
                      }}>
                        {fastMode ? 
                          "快速模式下，AI点评将立即返回，视频分析在后台进行" : 
                          "实时分析模式下，将等待全部分析完成后显示结果（约10-20秒）"}
                      </div>
                      </div>
                    )}
                    
                    {/* 用户准备按钮 */}
                    {!isRecording && !videoUrl && !userReady && (
                      <div style={{ marginTop: 10, marginBottom: 16 }}>
                <button
                          onClick={(e) => {
                            e.preventDefault();
                            console.log('准备开始录制');
                            setUserReady(true);
                          }}
                          type="button"
                          style={{
                            padding: '10px 24px',
                            fontSize: 16,
                            fontWeight: 600,
                            borderRadius: 8,
                            background: 'linear-gradient(90deg, #00C4B4 0%, #3E7BFA 100%)',
                            color: '#fff',
                            border: 'none',
                            cursor: 'pointer',
                            boxShadow: '0 0 10px rgba(62,123,250,0.3)',
                            animation: 'pulse 1.5s infinite'
                          }}
                        >
                          我准备好了，开始答题
                </button>
                        <style>
                          {`@keyframes pulse { 
                            0% { box-shadow: 0 0 5px rgba(62,123,250,0.3); } 
                            50% { box-shadow: 0 0 15px rgba(62,123,250,0.6); } 
                            100% { box-shadow: 0 0 5px rgba(62,123,250,0.3); }
                          }`}
                        </style>
                      </div>
                    )}
                    
                    {/* 录制时红点闪烁提示 */}
                    {isRecording && (
                      <div style={{ marginBottom: 16, color: THEME.text }}>
              <span style={{
                          display: 'inline-block',
                          width: 10,
                          height: 10,
                          borderRadius: '50%',
                          background: THEME.error,
                          marginRight: 8,
                          animation: 'blinker 1s linear infinite'
                        }} />
                        正在录制...
                        <style>
                          {`@keyframes blinker { 50% { opacity: 0.2; } }`}
                        </style>
            </div>
                    )}
                    
                    <div style={{ display: 'flex', justifyContent: 'center', gap: 16 }}>
                      {isRecording && (
              <button
                          onClick={(e) => {
                            e.preventDefault(); // 防止表单提交
                            console.log('停止录制按钮点击');
                            stopRecording();
                            // 确保在停止录制后立即处理视频预览
                            setTimeout(() => {
                              if (chunksRef.current.length > 0) {
                                const blob = new Blob(chunksRef.current, { type: 'video/webm' });
                                setVideoBlob(blob);
                                setVideoUrl(URL.createObjectURL(blob));
                              }
                            }, 100);
                          }} 
                          type="button" // 确保不是submit类型
                          style={{ 
                            padding: '8px 20px',
                            fontSize: 16,
                            fontWeight: 600,
                            borderRadius: 8,
                            background: THEME.error,
                            color: '#fff',
                            border: 'none',
                            cursor: 'pointer'
                          }}
                        >
                          停止录制
              </button>
                      )}
                      {videoUrl && !isRecording && (
                        <>
                          <button
                            onClick={(e) => {
                              e.preventDefault(); // 防止表单提交
                              console.log('重新录制按钮点击');
                              handleReRecord();
                            }}
                            type="button" // 确保不是submit类型
                            disabled={isWaitingAIFeedback}
                            style={{ 
                              padding: '8px 20px',
                              fontSize: 16,
                              fontWeight: 600,
                              borderRadius: 8,
                              background: '#f0f0f0',
                              color: THEME.text,
                              border: 'none',
                              cursor: isWaitingAIFeedback ? 'not-allowed' : 'pointer',
                              opacity: isWaitingAIFeedback ? 0.6 : 1
                            }}
                          >
                            重新录制
                          </button>
                          <button 
                            onClick={(e) => {
                              e.preventDefault(); // 防止表单提交
                              console.log('回答完毕按钮点击');
                              handleFinishVideoAnswer();
                            }}
                            type="button" // 确保不是submit类型
                            disabled={isWaitingAIFeedback}
                            style={{ 
                              padding: '8px 20px',
                              fontSize: 16,
                              fontWeight: 600,
                              borderRadius: 8,
                              background: THEME.gradient,
                              color: '#fff',
                              border: 'none',
                              cursor: isWaitingAIFeedback ? 'not-allowed' : 'pointer',
                              opacity: isWaitingAIFeedback ? 0.6 : 1
                            }}
                          >
                            回答完毕
                          </button>
                        </>
              )}
            </div>
                    
                    {/* AI回复中loading动画 */}
                    {isWaitingAIFeedback && (
                      <div style={{ marginTop: 16, color: THEME.primary, fontSize: 15, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                        <span style={{
                          display: 'inline-block',
                          width: 16,
                          height: 16,
                          border: `3px solid ${THEME.primary}`,
                          borderTop: '3px solid transparent',
                          borderRadius: '50%',
                          marginRight: 8,
                          animation: 'spin 1s linear infinite'
                        }} />
                        AI回复中...
                      </div>
                    )}
                  </div>
                )}
                
                {/* 作答方式选择 */}
                <div style={{ 
                  display: 'flex', 
                  flexWrap: 'wrap',
                  alignItems: 'center', 
                  gap: 16, 
                  marginBottom: 16 
                }}>
              <button
                onClick={(e) => { 
                  e.preventDefault();
                  setIsVideoMode(true); 
                  setShowVideoModal(true); 
                }}
                type="button"
                style={{ 
                  padding: '10px 20px',
                  fontSize: 15,
                  fontWeight: 600,
                  borderRadius: 8,
                  background: THEME.gradient,
                  color: '#fff',
                  border: 'none',
                  cursor: 'pointer',
                  display: 'flex',
                  alignItems: 'center'
                }}
              >
                <span style={{ marginRight: 8 }}>📹</span> 视频作答
              </button>
                  
                  <label style={{ 
                    display: 'flex', 
                    alignItems: 'center', 
                    fontSize: 15,
                    cursor: 'pointer'
                  }}>
                    <input 
                      type="checkbox" 
                      checked={appendMode} 
                      onChange={e => setAppendMode(e.target.checked)} 
                      style={{ marginRight: 8, transform: 'scale(1.2)' }} 
                    /> 
                    启用追问模式
              </label>
            </div>
                
                {/* 文本作答区 */}
            {!isVideoMode && (
                  <>
                    <div style={{
                      background: 'rgba(62, 123, 250, 0.05)',
                      border: '1px solid rgba(62, 123, 250, 0.1)',
                      borderRadius: 8,
                      padding: 12,
                      fontSize: 13,
                      color: THEME.textLight,
                      marginBottom: 16,
                      lineHeight: 1.5
                    }}>
                      <div style={{ fontWeight: 600, color: THEME.primary, marginBottom: 2 }}>文本作答说明：</div>
                      使用文本作答时，系统不会对您的表情和肢体动作进行分析。
                      {fastMode ? "快速模式下，AI点评将立即返回，其他评测在后台处理。" : "实时分析模式下，需要等待约5-10秒获取全面分析结果。"}
                    </div>
              <textarea
                value={inputText}
                onChange={e => setInputText(e.target.value)}
                disabled={answering}
                style={{
                  width: '100%',
                        height: 160,
                        padding: 16,
                        fontSize: 16,
                        borderRadius: 12,
                        border: '1px solid #e0e0e0',
                        resize: 'vertical',
                        marginBottom: 16,
                        background: answering ? '#f9f9f9' : '#fff'
                }}
                placeholder="请输入你的答案..."
              />
              <button
                onClick={handleSubmit}
                disabled={answering || !inputText.trim()}
                      style={{ 
                        padding: '10px 24px',
                        fontSize: 16,
                        fontWeight: 600,
                        borderRadius: 8,
                        background: THEME.gradient,
                        color: '#fff',
                        border: 'none',
                        cursor: (answering || !inputText.trim()) ? 'not-allowed' : 'pointer',
                        opacity: (answering || !inputText.trim()) ? 0.6 : 1
                      }}
              >
                提交答案
              </button>
                  </>
            )}
                
                {/* 追问处理 */}
                {isFollowup && (
            <div style={{
                    marginTop: 24,
                    padding: 16, 
                    background: 'rgba(62, 123, 250, 0.05)', 
              borderRadius: 12,
                    border: '1px solid rgba(62, 123, 250, 0.1)'
                  }}>
                    <div style={{ 
                      display: 'flex', 
                      alignItems: 'center',
                      marginBottom: 12
                    }}>
                      <span style={{
                        width: 24,
                        height: 24,
                        borderRadius: '50%',
                        background: 'rgba(62, 123, 250, 0.1)',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        fontSize: 14,
                        marginRight: 8
                      }}>❓</span>
                      <span style={{ color: THEME.primary, fontWeight: 600 }}>AI追问环节</span>
          </div>
                    
                    <p style={{ fontSize: 14, color: THEME.textLight, marginBottom: 16 }}>
                      追问可以测试您的应变能力，您可以选择回答或跳过
                      {current === aiQuestions.length - 1 ? "（跳过将直接显示报告）" : ""}
                    </p>
                    
                    <button
                      onClick={handleSkipFollowup}
            style={{
                        padding: '8px 20px',
                        fontSize: 15,
                        fontWeight: 600,
                        borderRadius: 8,
                        background: '#f0f0f0',
                        color: THEME.text,
                        border: 'none',
                        cursor: 'pointer'
                      }}
                    >
                      跳过追问{current === aiQuestions.length - 1 ? "，查看报告" : "，下一题"}
                    </button>
                  </div>
                )}
              </div>
              
              {/* 虚拟人字幕 */}
              {subtitle && (
            <div style={{
                  background: '#fff',
                  borderRadius: 16,
                  padding: 20,
                  marginBottom: 24,
                  boxShadow: THEME.shadow,
                  border: `1px solid ${THEME.border}`,
                  color: THEME.text,
                  fontSize: 16,
                  lineHeight: 1.6
                }}>
                  <div style={{ 
                    display: 'flex',
                    alignItems: 'center',
                    marginBottom: 8,
                    color: THEME.primary,
                    fontWeight: 600
                  }}>
                    <span style={{
                      width: 24,
                      height: 24,
                      borderRadius: '50%',
                      background: THEME.primary,
                      color: '#fff',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      fontSize: 14,
                      marginRight: 8
                    }}>AI</span>
                    虚拟面试官
                  </div>
                  {subtitle}
                </div>
              )}
            </div>
            
            {/* 右侧分析面板 */}
            {(poseScore || expressionScore || evaluation) && (
              <div style={{ flex: '0 0 300px' }}>
                <div style={{ position: 'sticky', top: 24 }}>
                  <div style={{
                    background: '#fff',
                    borderRadius: 16,
                    padding: 24,
                    boxShadow: THEME.shadow,
                    marginBottom: 24
                  }}>
                    <h3 style={{ margin: '0 0 20px 0', fontSize: 18, fontWeight: 600, color: THEME.text }}>
                      实时能力分析
                    </h3>
                    
                    {/* 实时评测提示 */}
                    <div style={{ 
                      padding: '8px 12px',
                      background: 'rgba(62, 123, 250, 0.05)',
                      border: '1px solid rgba(62, 123, 250, 0.1)',
                      borderRadius: 8,
                      fontSize: 13,
                      color: THEME.textLight,
                      marginBottom: 20,
                      lineHeight: 1.5
                    }}>
                      <div style={{ fontWeight: 600, color: THEME.primary, marginBottom: 2 }}>分析面板说明：</div>
                      此面板实时显示您的表情、肢体语言和语音评测结果。
                      {fastMode ? "快速模式下，语音评测可能会延迟显示。" : ""}
                    </div>
                    
                    {/* 肢体分析 */}
                    {poseScore && Object.keys(poseScore).some(key => key in poseLabelMap) && (
                      <div style={{ marginBottom: 24 }}>
                        <h4 style={{ margin: '0 0 12px 0', fontSize: 16, fontWeight: 600, color: THEME.primary }}>肢体表现</h4>
                        {Object.keys(poseScore).map(key => {
              if (!(key in poseLabelMap)) return null;
              const raw = poseScore[key] ?? 0;
              const percent = Math.round(raw * 100);
                          const barWidth = Math.max(percent, 5);
                          
                          let barColor = THEME.success;
                          if (percent < 60) barColor = THEME.error;
                          else if (percent < 80) barColor = THEME.warning;
                          
              return (
                            <div key={key} style={{ marginBottom: 10 }}>
                              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 14, marginBottom: 4 }}>
                                <span>{poseLabelMap[key]}</span>
                                <span style={{ fontWeight: 600, color: barColor }}>{percent}</span>
                              </div>
                              <div style={{ height: 6, background: '#f0f0f0', borderRadius: 3, overflow: 'hidden' }}>
                    <div style={{
                                  height: '100%',
                      width: `${barWidth}%`,
                      background: barColor,
                                  borderRadius: 3,
                      transition: 'width 0.3s'
                                }} />
                  </div>
                </div>
              );
            })}
                      </div>
                    )}
                    
                    {/* 表情分析 */}
                    {expressionScore && Object.keys(expressionScore).length > 0 && (
                      <div style={{ marginBottom: 24 }}>
                        <h4 style={{ margin: '0 0 12px 0', fontSize: 16, fontWeight: 600, color: THEME.primary }}>表情分析</h4>
            {/* 主表情高亮 */}
                        {(() => {
                          const maxExp = Object.entries(expressionScore).reduce<[string, number]>(
                            (a, b) => a[1] > (b[1] as number) ? a : [b[0], b[1] as number], 
                            ["", 0]
                          );
                          return maxExp[0] ? (
                            <div style={{ 
                              padding: '6px 12px', 
                              background: 'rgba(62, 123, 250, 0.1)', 
                              borderRadius: 6,
                              display: 'inline-block',
                              marginBottom: 12,
                              fontSize: 14,
                              fontWeight: 600,
                              color: THEME.primary
                            }}>
                  主表情：{expressionLabelMap[maxExp[0]]}
                </div>
                          ) : null;
            })()}
                        
                        {Object.keys(expressionScore).map(key => {
                if (!(key in expressionLabelMap)) return null;
                const raw = expressionScore[key] ?? 0;
                const percent = Math.round(raw * 100);
                          const barWidth = Math.max(percent, 5);
                          
                return (
                            <div key={key} style={{ marginBottom: 10 }}>
                              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 14, marginBottom: 4 }}>
                                <span>{expressionLabelMap[key]}</span>
                                <span style={{ fontWeight: 600 }}>{percent}%</span>
                              </div>
                              <div style={{ height: 6, background: '#f0f0f0', borderRadius: 3, overflow: 'hidden' }}>
                      <div style={{
                                  height: '100%',
                        width: `${barWidth}%`,
                                  background: THEME.secondary,
                                  borderRadius: 3,
                        transition: 'width 0.3s'
                                }} />
                    </div>
                  </div>
                );
                        })}
            </div>
                    )}
                    
                    {/* 语音评测 */}
            {evaluation && (
                      <div>
                        <h4 style={{ margin: '0 0 12px 0', fontSize: 16, fontWeight: 600, color: THEME.primary }}>语音评测</h4>
                        
                        {evaluation.errorMessage ? (
                          // 显示评测错误信息
                          <div style={{ 
                            padding: 12, 
                            background: 'rgba(255, 82, 82, 0.1)', 
                            borderRadius: 8, 
                            color: THEME.error,
                            fontSize: 14,
                            marginBottom: 12
                          }}>
                            <div style={{ fontWeight: 600, marginBottom: 4 }}>评测服务返回错误</div>
                            <div>{evaluation.errorMessage}</div>
                            {evaluation.desc && <div style={{ marginTop: 8 }}>{evaluation.desc}</div>}
                          </div>
                        ) : (
                          // 显示正常评测结果
                          <>
                            <div style={{ 
                              display: 'flex', 
                              justifyContent: 'space-between',
                              background: 'rgba(62, 123, 250, 0.05)',
                              padding: '12px 16px',
                              borderRadius: 8,
                              marginBottom: 12
                            }}>
                              <span style={{ fontWeight: 600, fontSize: 15 }}>总分</span>
                              <span style={{ 
                                fontSize: 18, 
                                fontWeight: 700, 
                                color: THEME.primary 
                              }}>{evaluation.totalScore ?? '-'}</span>
                            </div>
                            
                            
                            <div style={{ display: 'flex', gap: 12, marginBottom: 16 }}>
                              <div style={{ 
                                flex: 1, 
                                padding: '10px 12px', 
                                background: '#f9f9f9', 
                                borderRadius: 8, 
                                textAlign: 'center' 
                              }}>
                                <div style={{ fontSize: 13, color: THEME.textLight, marginBottom: 4 }}>发音</div>
                                <div style={{ fontWeight: 600 }}>{evaluation.pronunciationScore ?? '-'}</div>
                              </div>
                              
                              <div style={{ 
                                flex: 1, 
                                padding: '10px 12px', 
                                background: '#f9f9f9', 
                                borderRadius: 8, 
                                textAlign: 'center' 
                              }}>
                                <div style={{ fontSize: 13, color: THEME.textLight, marginBottom: 4 }}>节奏</div>
                                <div style={{ fontWeight: 600 }}>{evaluation.rhythmScore ?? '-'}</div>
                              </div>
                            </div>
                            
                {evaluation.feedback && evaluation.feedback.length > 0 && (
                              <div>
                                <h5 style={{ margin: '0 0 8px 0', fontSize: 14, fontWeight: 600 }}>改进建议</h5>
                                <ul style={{ margin: 0, paddingLeft: 20, fontSize: 14, color: THEME.textLight }}>
                      {evaluation.feedback.map((item: string, idx: number) => (
                                    <li key={idx} style={{ marginBottom: 4 }}>{item}</li>
                      ))}
                    </ul>
                  </div>
                            )}
                          </>
                )}
              </div>
            )}
                    
                    {/* 个性化建议 */}
                    {(poseScore || expressionScore) && (
                      <div style={{ 
                        marginTop: 20, 
                        padding: 12, 
                        background: 'rgba(0, 196, 180, 0.1)', 
                        borderRadius: 8,
                        fontSize: 14,
                        color: THEME.secondary,
                        fontWeight: 500
                      }}>
                        <div style={{ fontWeight: 600, marginBottom: 4 }}>建议：</div>
                        {getAdvice(poseScore, expressionScore) || '继续保持良好的表现！'}
          </div>
        )}
      </div>
                </div>
              </div>
            )}
          </div>
        )}
      </div>
      
      {showReport && (
        <div style={{
          width: '100%',
          height: '100vh',
          background: THEME.light,
          padding: '32px 0',
            position: 'fixed',
            left: 0,
            top: 0,
            zIndex: 9999,
            overflowY: 'auto',
          maxHeight: '100vh',
            display: 'flex',
          flexDirection: 'column'
        }}>
          <div style={{ 
            maxWidth: 1200, 
            margin: '0 auto', 
            padding: '0 24px', 
            paddingBottom: '80px',
            width: '100%',
            flex: '1 1 auto',
            overflowY: 'auto'
          }}>
            <div style={{ 
              display: 'flex', 
              justifyContent: 'space-between', 
              alignItems: 'center', 
              marginBottom: 32,
              position: 'sticky',
              top: 0,
              background: THEME.light,
              padding: '16px 0',
              zIndex: 100,
              boxShadow: '0 2px 8px rgba(0,0,0,0.05)'
            }}>
              <h1 style={{ fontSize: 28, fontWeight: 700, color: THEME.text, margin: 0 }}>面试综合评估报告</h1>
              
              <button
                onClick={() => { 
                  setShowReport(false); 
                  setCurrent(0); 
                  setStarted(false); 
                  setReportData(null); 
                  // 确保隐藏报告时同时隐藏生成报告按钮
                  setShowGenerateReportButton(false);
                }}
                style={{ 
                  padding: '10px 24px',
                  fontSize: 16,
                  fontWeight: 600,
                  borderRadius: 8,
                  background: THEME.gradient,
                  color: '#fff',
                  border: 'none',
                  cursor: 'pointer',
                  display: 'flex',
                  alignItems: 'center'
                }}
              >
                返回首页
              </button>
            </div>
            
            {/* 处理中提示 */}
            {reportData && reportData.hasProcessingAnswers && (
          <div style={{
                background: 'rgba(255,186,0,0.1)',
                border: '1px solid rgba(255,186,0,0.3)',
                borderRadius: 12,
                padding: 16,
                marginBottom: 24,
            display: 'flex',
                alignItems: 'center',
                color: THEME.warning
              }}>
                <span style={{
                  display: 'inline-block',
                  width: 18,
                  height: 18,
                  borderRadius: '50%',
                  border: `2px solid ${THEME.warning}`,
                  borderTopColor: 'transparent',
                  marginRight: 12,
                  animation: 'spin 1s linear infinite'
                }} />
                <span>部分答题正在后台分析中，完整评测将陆续更新，可稍后在面试历史中查看全部结果</span>
              </div>
            )}
            
            {/* 报告使用指南 */}
            <div style={{
              background: 'rgba(62, 123, 250, 0.05)',
              border: '1px solid rgba(62, 123, 250, 0.1)',
              borderRadius: 12,
              padding: 16,
              marginBottom: 24,
              color: THEME.text,
              fontSize: 14
            }}>
              <div style={{ 
              display: 'flex',
                alignItems: 'center', 
                fontWeight: 600,
                color: THEME.primary,
                marginBottom: 8
              }}>
                <span style={{
                  width: 20,
                  height: 20,
                  borderRadius: '50%',
                  background: 'rgba(62, 123, 250, 0.1)',
                  display: 'inline-flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  marginRight: 8,
                  fontSize: 12
                }}>i</span>
                报告使用指南
              </div>
              <ul style={{ margin: 0, paddingLeft: 20, lineHeight: 1.6 }}>
                <li>左侧<strong>能力分析</strong>展示您的综合能力雷达图及评价</li>
                <li>右侧<strong>答题回顾</strong>展示您的所有答题记录及AI点评</li>
                <li>对于视频作答，部分评测可能需要后台继续处理一段时间</li>
                <li>您可以查看<strong>改进建议</strong>和<strong>推荐资源</strong>进一步提升面试能力</li>
              </ul>
            </div>
            
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 24 }}>
              {/* 左栏：能力分析和建议 */}
              <div style={{ flex: '1 1 400px' }}>
                {/* 能力雷达图卡片 */}
              <div style={{
                  background: '#fff',
                  borderRadius: 16,
                  padding: 24,
                  marginBottom: 24,
                  boxShadow: THEME.shadow
                }}>
                  <h2 style={{ fontSize: 20, fontWeight: 700, color: THEME.text, marginBottom: 24 }}>能力分析</h2>
                  
                {reportData && reportData.abilities && Object.keys(reportData.abilities).length > 0 ? (
                    <ReactEcharts 
                      option={{
                    tooltip: {},
                    radar: {
                          indicator: Object.keys(reportData.abilities).map((name) => ({ name, max: 100 })),
                          splitLine: { lineStyle: { color: '#e0e0e0' } },
                          splitArea: { show: false },
                          axisLine: { lineStyle: { color: '#e0e0e0' } },
                          name: { textStyle: { color: THEME.text } }
                    },
                    series: [{
                      type: 'radar',
                          data: [{ 
                            value: Object.values(reportData.abilities).map((v: any) => Math.round(Number(v))), 
                            name: '能力分布',
                            areaStyle: { color: 'rgba(62, 123, 250, 0.2)' },
                            lineStyle: { color: THEME.primary },
                            itemStyle: { color: THEME.primary }
                          }]
                        }]
                      }} 
                      style={{ height: 400 }} 
                    />
                  ) : (
                    <div style={{ 
                      height: 400, 
                      display: 'flex', 
                      alignItems: 'center', 
                      justifyContent: 'center', 
                      color: THEME.textLight,
                      flexDirection: 'column'
                    }}>
                      <div style={{ 
                        width: 40, 
                        height: 40, 
                        border: `3px solid ${THEME.primary}`, 
                        borderTopColor: 'transparent',
                        borderRadius: '50%',
                        marginBottom: 16,
                        animation: 'spin 1s linear infinite'
                      }} />
                      能力数据加载中...
                  </div>
                )}
              </div>
                
                {/* 总结建议卡片 */}
                {reportData && (
              <div style={{
                    background: '#fff',
                    borderRadius: 16,
                    padding: 24,
                    marginBottom: 24,
                    boxShadow: THEME.shadow
                  }}>
                    {typeof reportData.totalScore !== 'undefined' && (
                      <div style={{ 
                        marginBottom: 24, 
                        display: 'flex', 
                        alignItems: 'center', 
                        justifyContent: 'space-between' 
                      }}>
                        <h2 style={{ fontSize: 20, fontWeight: 700, color: THEME.text, margin: 0 }}>AI总评分</h2>
                        <div style={{ 
                          fontSize: 32, 
                          fontWeight: 800, 
                          color: THEME.primary,
                          width: 60,
                          height: 60,
                          display: 'flex',
                          alignItems: 'center',
                          justifyContent: 'center',
                          borderRadius: '50%',
                          background: 'rgba(62, 123, 250, 0.1)'
                        }}>
                          {reportData.totalScore}
                        </div>
                  </div>
                    )}
                    
                    {reportData.advantages && (
                      <div style={{ marginBottom: 24 }}>
                        <h3 style={{ 
                          fontSize: 16, 
                          fontWeight: 600, 
                          color: THEME.success, 
                          marginBottom: 12,
                          display: 'flex',
                          alignItems: 'center' 
                        }}>
                          <span style={{ 
                            width: 24, 
                            height: 24, 
                            background: 'rgba(19,206,102,0.1)', 
                            borderRadius: '50%',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            marginRight: 8
                          }}>+</span>
                          主要优势
                        </h3>
                        <div style={{ 
                          background: 'rgba(19,206,102,0.05)', 
                          padding: 16, 
                          borderRadius: 8,
                          fontSize: 15,
                          lineHeight: 1.6
                        }}>
                          {reportData.advantages}
                        </div>
                      </div>
                    )}
                    
                    {reportData.disadvantages && (
                      <div style={{ marginBottom: 24 }}>
                        <h3 style={{ 
                          fontSize: 16, 
                          fontWeight: 600, 
                          color: THEME.error, 
                          marginBottom: 12,
                          display: 'flex',
                          alignItems: 'center' 
                        }}>
                          <span style={{ 
                            width: 24, 
                            height: 24, 
                            background: 'rgba(255,82,82,0.1)', 
                            borderRadius: '50%',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            marginRight: 8
                          }}>-</span>
                          需要改进
                        </h3>
                        <div style={{ 
                          background: 'rgba(255,82,82,0.05)', 
                          padding: 16, 
                          borderRadius: 8,
                          fontSize: 15,
                          lineHeight: 1.6
                        }}>
                          {reportData.disadvantages}
                        </div>
                      </div>
                    )}
                    
                    {reportData.advice && (
                      <div>
                        <h3 style={{ 
                          fontSize: 16, 
                          fontWeight: 600, 
                          color: THEME.primary, 
                          marginBottom: 12,
                          display: 'flex',
                          alignItems: 'center' 
                        }}>
                          <span style={{ 
                            width: 24, 
                            height: 24, 
                            background: 'rgba(62,123,250,0.1)', 
                            borderRadius: '50%',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            marginRight: 8
                          }}>i</span>
                          改进建议
                        </h3>
                        <div style={{ 
                          background: 'rgba(62,123,250,0.05)', 
                          padding: 16, 
                          borderRadius: 8,
                          fontSize: 15,
                          lineHeight: 1.6
                        }}>
                          {reportData.advice}
                      </div>
                  </div>
                )}
              </div>
                )}
                
                {/* 推荐资源卡片 */}
              {reportData && reportData.recommendations && reportData.recommendations.length > 0 && (
            <div style={{
                    background: '#fff',
                    borderRadius: 16,
                    padding: 24,
                    marginBottom: 24,
                    boxShadow: THEME.shadow
                  }}>
                    <h2 style={{ fontSize: 20, fontWeight: 700, color: THEME.text, marginBottom: 16 }}>个性化推荐资源</h2>
                    <ul style={{ margin: 0, padding: '0 0 0 12px' }}>
                    {reportData.recommendations.map((item: any, idx: number) => (
                        <li key={idx} style={{ marginBottom: 12, fontSize: 15 }}>
                          <a 
                            href={item.url} 
                            target="_blank" 
                            rel="noopener noreferrer" 
                            style={{ 
                              color: THEME.primary, 
                              fontWeight: 500, 
                              textDecoration: 'none',
                              display: 'inline-block',
                              borderBottom: `1px solid ${THEME.primary}`,
                              paddingBottom: 2
                            }}
                          >
                            {item.title}
                          </a>
                      </li>
                    ))}
                  </ul>
              </div>
              )}
            </div>
              
              {/* 右栏：答题回顾 */}
              <div style={{ flex: '1.2 1 500px' }}>
            <div style={{
                  background: '#fff',
                  borderRadius: 16,
                  padding: 24,
                  boxShadow: THEME.shadow
                }}>
                  <h2 style={{ fontSize: 20, fontWeight: 700, color: THEME.text, marginBottom: 24 }}>答题回顾</h2>
                  
                  {/* 答题列表 */}
                  {reportData && reportData.answers ? (
                    <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
                      {reportData.answers.map((item: any, idx: number) => (
                    <div key={idx} style={{
                          border: '1px solid #e0e0e0',
                          borderRadius: 12,
                          padding: 20,
                          background: '#f9f9f9'
                        }}>
                          <div style={{ marginBottom: 12, display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                            <h3 style={{ 
                              margin: 0, 
                              fontSize: 16, 
                              fontWeight: 600,
                              color: THEME.text
                            }}>
                        题目{idx + 1}：{item.question}
                            </h3>
                            
                            {/* 状态标签 */}
                            <div>
                              {item.status === '处理中' && (
                                <span style={{ 
                                  fontSize: 12, 
                                  fontWeight: 500,
                                  color: THEME.warning, 
                                  background: 'rgba(255,186,0,0.1)', 
                                  padding: '4px 8px', 
                                  borderRadius: 12,
                                  display: 'inline-flex',
                                  alignItems: 'center'
                                }}>
                                  <span style={{
                                    display: 'inline-block',
                                    width: 8,
                                    height: 8,
                                    borderRadius: '50%',
                                    border: `2px solid ${THEME.warning}`,
                                    borderTopColor: 'transparent',
                                    marginRight: 4,
                                    animation: 'spin 1s linear infinite'
                                  }} />
                                  分析中
                                </span>
                              )}
                              
                              {item.status === '评测服务返回错误' && (
                                <span style={{ 
                                  fontSize: 12, 
                                  fontWeight: 500,
                                  color: THEME.error, 
                                  background: 'rgba(255,82,82,0.1)', 
                                  padding: '4px 8px', 
                                  borderRadius: 12,
                                  display: 'inline-flex',
                                  alignItems: 'center'
                                }}>
                                  评测服务返回错误
                                </span>
                              )}
                              
                              {item.status === '解析超时' && (
                                <span style={{ 
                                  fontSize: 12, 
                                  fontWeight: 500,
                                  color: THEME.warning, 
                                  background: 'rgba(255,186,0,0.1)', 
                                  padding: '4px 8px', 
                                  borderRadius: 12,
                                  display: 'inline-flex',
                                  alignItems: 'center'
                                }}>
                                  评测解析超时
                                </span>
                              )}
                      </div>
                          </div>
                          
                          {/* 作答内容 */}
                      {item.answer && (
                            <div style={{ marginBottom: 12 }}>
                              <div style={{ fontSize: 14, fontWeight: 600, color: THEME.textLight, marginBottom: 4 }}>你的作答</div>
                              <div style={{ 
                                background: '#fff', 
                                border: '1px solid #e0e0e0', 
                                borderRadius: 8, 
                                padding: 12,
                                fontSize: 14,
                                lineHeight: 1.5
                              }}>
                                {item.answer}
                              </div>
                        </div>
                      )}
                          
                          {/* AI点评 */}
                      {item.ai_feedback && (
                            <div style={{ marginBottom: 12 }}>
                              <div style={{ fontSize: 14, fontWeight: 600, color: THEME.textLight, marginBottom: 4 }}>AI点评</div>
                              <div style={{ 
                                background: 'rgba(62,123,250,0.05)',
                                border: '1px solid rgba(62,123,250,0.1)',
                                borderRadius: 8, 
                                padding: 12,
                                fontSize: 14,
                                lineHeight: 1.5,
                                color: THEME.text
                              }}>
                                {item.ai_feedback}
                              </div>
                        </div>
                      )}
                          
                          {/* 追问历史 */}
                      {item.followups && item.followups.length > 0 && (
                            <div style={{ marginTop: 16 }}>
                              <div style={{ 
                                fontSize: 14, 
                                fontWeight: 600, 
                                color: THEME.primary, 
                                marginBottom: 8,
                                borderBottom: '1px solid #e0e0e0',
                                paddingBottom: 8
                              }}>追问历史</div>
                              
                              <div style={{ paddingLeft: 16 }}>
                          {item.followups.map((f: any, fidx: number) => (
                                  <div key={fidx} style={{ marginBottom: 16, position: 'relative' }}>
                                    {/* 左侧连接线 */}
                                    <div style={{
                                      position: 'absolute',
                                      left: -16,
                                      top: 0,
                                      bottom: 0,
                                      width: 2,
                                      background: THEME.primary,
                                      opacity: 0.3
                                    }} />
                                    
                                    <div style={{ marginBottom: 8, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                                      <div style={{ fontWeight: 600, color: THEME.primary, fontSize: 14 }}>
                                        追问{fidx + 1}：{f.question}
                    </div>
                                      
                                      {/* 状态标签 */}
                                      {f.status === '处理中' && (
                                        <span style={{ 
                                          fontSize: 12, 
                                          fontWeight: 500,
                                          color: THEME.warning, 
                                          background: 'rgba(255,186,0,0.1)', 
                                          padding: '2px 6px', 
                                          borderRadius: 10,
                                          display: 'inline-flex',
                                          alignItems: 'center'
                                        }}>
                                          <span style={{
                                            display: 'inline-block',
                                            width: 6,
                                            height: 6,
                                            borderRadius: '50%',
                                            border: `1px solid ${THEME.warning}`,
                                            borderTopColor: 'transparent',
                                            marginRight: 4,
                                            animation: 'spin 1s linear infinite'
                                          }} />
                                          分析中
                                        </span>
                                      )}
                                      
                                      {f.status === '评测服务返回错误' && (
                                        <span style={{ 
                                          fontSize: 12, 
                                          fontWeight: 500,
                                          color: THEME.error, 
                                          background: 'rgba(255,82,82,0.1)', 
                                          padding: '2px 6px', 
                                          borderRadius: 10,
                                          display: 'inline-flex',
                                          alignItems: 'center'
                                        }}>
                                          评测服务返回错误
                                        </span>
                                      )}
                                      
                                      {f.status === '解析超时' && (
                                        <span style={{ 
                                          fontSize: 12, 
                                          fontWeight: 500,
                                          color: THEME.warning, 
                                          background: 'rgba(255,186,0,0.1)', 
                                          padding: '2px 6px', 
                                          borderRadius: 10,
                                          display: 'inline-flex',
                                          alignItems: 'center'
                                        }}>
                                          评测解析超时
                                        </span>
                      )}
                    </div>
                                    
                                    {f.answer && (
                                      <div style={{ marginBottom: 8, fontSize: 13 }}>
                                        <span style={{ color: THEME.textLight, fontWeight: 500 }}>你的作答：</span>
                                        <span>{f.answer}</span>
                </div>
                                    )}
                                    
                                    {f.ai_feedback && (
                                      <div style={{ fontSize: 13 }}>
                                        <span style={{ color: THEME.textLight, fontWeight: 500 }}>AI点评：</span>
                                        <span>{f.ai_feedback}</span>
              </div>
                                    )}
            </div>
                                ))}
          </div>
        </div>
      )}
                        </div>
                      ))}
                    </div>
                  ) : (
                    <div style={{ 
                      padding: 40, 
                      textAlign: 'center', 
                      color: THEME.textLight,
                      display: 'flex',
                      flexDirection: 'column',
                      alignItems: 'center',
                      justifyContent: 'center'
                    }}>
                      <div style={{ 
                        width: 40, 
                        height: 40, 
                        border: `3px solid ${THEME.primary}`, 
                        borderTopColor: 'transparent',
                        borderRadius: '50%',
                        marginBottom: 16,
                        animation: 'spin 1s linear infinite'
                      }} />
                      答题数据加载中...
        </div>
      )}
        </div>
              </div>
            </div>
            
            <div style={{ textAlign: 'center', margin: '40px 0', fontSize: 14, color: THEME.textLight }}>
              © AI模拟面试系统 - 面试反馈报告
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default InterviewVirtualModal
