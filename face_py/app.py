from flask import Flask, request, jsonify
import cv2
import mediapipe as mp
import numpy as np
from flask_cors import CORS
import os

app = Flask(__name__)
CORS(app)
mp_face_mesh = mp.solutions.face_mesh

@app.route('/')
def hello_world():
    return 'Hello World!'

# 
# 自信度
# 头部抬起（鼻子高于肩膀）
# 肩膀平衡（左右肩高度差小）
# 脊柱挺直（耳朵与肩膀的垂直距离大）
# 专注度
# 面部正对摄像头（鼻子x坐标接近肩膀中点）
# 头部左右偏转角度小（左右耳与鼻子的x坐标差距小）
# 表达力（手势）
# 手势幅度大（手腕远离肩膀，且在胸部以上）
# 手势对称（左右手都在活动）
# 手势自然（手腕与肩膀的y坐标差不大，避免手下垂）
# 可增加的肢体特征（面试场景）
# 坐姿/站姿端正度
# 脊柱与肩膀、臀部的连线接近垂直，表示坐姿/站姿端正。
# 可用肩膀、臀部、耳朵的y坐标差来衡量。
# 身体前倾/后仰
# 鼻子y坐标与肩膀y坐标的差值，判断是否有明显前倾或后仰。
# 适度前倾有助于表达专注，过度则减分。
# 手部活跃度
# 多帧分析时，手腕坐标变化幅度大，说明手势丰富。
# 单帧可用手腕与肩膀的距离、手腕与头部的距离等。
# 双手可见性
# 判断左右手腕的可见性（MediaPipe的visibility属性），都可见加分。
# 手部位置合理性
# 手腕在胸部或肩膀附近为佳，过高（举手）或过低（放在腿上）都减分。
# 身体扭转度
# 左右肩膀的z坐标差，判断身体是否正对摄像头。
# 头部倾斜度
# 左右耳的y坐标差，判断头部是否歪斜。
# 新增：肢体分析接口
@app.route('/analyze_pose', methods=['POST'])
def analyze_pose():
    file = request.files['frame']
    img = cv2.imdecode(np.frombuffer(file.read(), np.uint8), cv2.IMREAD_COLOR)
    mp_pose = mp.solutions.pose
    with mp_pose.Pose(static_image_mode=True) as pose, \
         mp_face_mesh.FaceMesh(static_image_mode=True, max_num_faces=1) as face_mesh:
        results = pose.process(cv2.cvtColor(img, cv2.COLOR_BGR2RGB))
        face_results = face_mesh.process(cv2.cvtColor(img, cv2.COLOR_BGR2RGB))
        if not results.pose_landmarks:
            return jsonify({
                'score': 0.5,
                'message': 'No person detected, use default score 0.5 for all items'
            })
        lms = results.pose_landmarks.landmark

        # 置信度过滤函数
        def safe_lm(idx, min_vis=0.5):
            lm = lms[idx]
            if hasattr(lm, 'visibility') and lm.visibility < min_vis:
                return None
            return lm

        def safe_score(val, default=0.5):
            if val is None or np.isnan(val):
                return default
            return max(0, min(1, val))

        # 关键点
        nose = safe_lm(mp_pose.PoseLandmark.NOSE)
        left_shoulder = safe_lm(mp_pose.PoseLandmark.LEFT_SHOULDER)
        right_shoulder = safe_lm(mp_pose.PoseLandmark.RIGHT_SHOULDER)
        left_ear = safe_lm(mp_pose.PoseLandmark.LEFT_EAR)
        right_ear = safe_lm(mp_pose.PoseLandmark.RIGHT_EAR)
        left_wrist = safe_lm(mp_pose.PoseLandmark.LEFT_WRIST)
        right_wrist = safe_lm(mp_pose.PoseLandmark.RIGHT_WRIST)
        left_hip = safe_lm(mp_pose.PoseLandmark.LEFT_HIP)
        right_hip = safe_lm(mp_pose.PoseLandmark.RIGHT_HIP)

        # 1. 坐姿端正（自信度）
        if left_shoulder and right_shoulder and left_hip and right_hip:
            shoulder_width = abs(left_shoulder.x - right_shoulder.x) + 1e-6
            avg_shoulder_y = (left_shoulder.y + right_shoulder.y) / 2
            avg_hip_y = (left_hip.y + right_hip.y) / 2
            posture_straight = 1 - abs((avg_shoulder_y - avg_hip_y) / shoulder_width) * 2
        else:
            posture_straight = 0.5
        posture_straight = safe_score(posture_straight)

        # 2. 身体前倾/后仰
        if nose and left_shoulder and right_shoulder:
            avg_shoulder_y = (left_shoulder.y + right_shoulder.y) / 2
            head_body_diff = avg_shoulder_y - nose.y
            if 0.08 < head_body_diff < 0.18:
                lean_score = 1
            elif 0.03 < head_body_diff <= 0.08 or 0.18 <= head_body_diff < 0.25:
                lean_score = 0.7
            else:
                lean_score = 0.4
        else:
            lean_score = 0.5

        # 3. 手部活跃度
        if left_wrist and left_shoulder and right_wrist and right_shoulder:
            shoulder_width = abs(left_shoulder.x - right_shoulder.x) + 1e-6
            left_hand_dist = abs(left_wrist.x - left_shoulder.x) / shoulder_width
            right_hand_dist = abs(right_wrist.x - right_shoulder.x) / shoulder_width
            hand_activity = min(1, (left_hand_dist + right_hand_dist) / 2 * 1.5)
        else:
            hand_activity = 0.5

        # 4. 双手可见性
        hands_visible = 0.5
        if left_wrist and right_wrist:
            hands_visible = 1
        elif left_wrist or right_wrist:
            hands_visible = 0.7

        # 5. 手部位置合理性
        if left_wrist and right_wrist and left_shoulder and right_shoulder:
            avg_shoulder_y = (left_shoulder.y + right_shoulder.y) / 2
            shoulder_width = abs(left_shoulder.x - right_shoulder.x) + 1e-6
            left_hand_height = 1 - abs(left_wrist.y - avg_shoulder_y) / shoulder_width * 3
            right_hand_height = 1 - abs(right_wrist.y - avg_shoulder_y) / shoulder_width * 3
            hand_position = max(0, min(1, (left_hand_height + right_hand_height) / 2))
        else:
            hand_position = 0.5

        # 6. 身体扭转度
        if left_shoulder and right_shoulder:
            shoulder_twist = 1 - abs(left_shoulder.z - right_shoulder.z) * 10
        else:
            shoulder_twist = 0.5
        shoulder_twist = safe_score(shoulder_twist)

        # 7. 头部倾斜度
        if left_ear and right_ear and left_shoulder and right_shoulder:
            shoulder_width = abs(left_shoulder.x - right_shoulder.x) + 1e-6
            head_tilt = 1 - abs(left_ear.y - right_ear.y) / shoulder_width * 5
        else:
            head_tilt = 0.5
        head_tilt = safe_score(head_tilt)

        # 8. 眼神专注度
        eye_focus = 0.5
        expression_type = "neutral"
        expression_score = 0.5
        expression_scores = {
            "happy": 0,
            "surprised": 0,
            "serious": 0,
            "neutral": 0,
            "sad": 0,
            "confused": 0
        }
        if face_results and face_results.multi_face_landmarks:
            face_landmarks = face_results.multi_face_landmarks[0].landmark
            left_eye_points = [33, 133, 159, 145]
            right_eye_points = [362, 263, 386, 374]
            try:
                left_eye_center = np.mean([[face_landmarks[i].x, face_landmarks[i].y] for i in left_eye_points], axis=0)
                right_eye_center = np.mean([[face_landmarks[i].x, face_landmarks[i].y] for i in right_eye_points], axis=0)
                nose_tip = [face_landmarks[1].x, face_landmarks[1].y]
                avg_eye_y = (left_eye_center[1] + right_eye_center[1]) / 2
                nose_y = nose_tip[1]
                if abs(avg_eye_y - nose_y) < 0.01:
                    eye_focus = 1.0
                elif avg_eye_y > nose_y + 0.015 or avg_eye_y < nose_y - 0.015:
                    eye_focus = 0.5
                else:
                    eye_focus = 0.7
                avg_eye_x = (left_eye_center[0] + right_eye_center[0]) / 2
                nose_x = nose_tip[0]
                if abs(avg_eye_x - nose_x) > 0.03:
                    eye_focus -= 0.3
                # 表情分析
                upper_lip = face_landmarks[13]
                lower_lip = face_landmarks[14]
                left_mouth = face_landmarks[61]
                right_mouth = face_landmarks[291]
                left_eyebrow = face_landmarks[107]
                right_eyebrow = face_landmarks[336]
                mouth_open = abs(upper_lip.y - lower_lip.y) / (shoulder_width if shoulder_width > 0 else 1) * 10
                mouth_corners_y = (left_mouth.y + right_mouth.y) / 2
                mouth_center_y = (upper_lip.y + lower_lip.y) / 2
                smile_degree = (mouth_center_y - mouth_corners_y) / (shoulder_width if shoulder_width > 0 else 1) * 15
                sad_degree = (mouth_corners_y - mouth_center_y) / (shoulder_width if shoulder_width > 0 else 1) * 15
                eyebrow_height = ((left_eyebrow.y + right_eyebrow.y) / 2 - avg_eye_y) / (shoulder_width if shoulder_width > 0 else 1) * 10
                eyebrow_diff = (left_eyebrow.y - right_eyebrow.y) / (shoulder_width if shoulder_width > 0 else 1) * 10
                if smile_degree > 0.3 and mouth_open < 0.2:
                    expression_scores["happy"] = min(1, smile_degree * 1.5)
                if smile_degree > 0.3 and mouth_open >= 0.2:
                    expression_scores["happy"] = min(1, smile_degree * 1.2 + mouth_open * 0.8)
                if mouth_open > 0.4:
                    expression_scores["surprised"] = min(1, mouth_open * 1.2)
                if eyebrow_height < -0.15 and smile_degree < 0.2:
                    expression_scores["serious"] = min(1, abs(eyebrow_height) * 1.2)
                if sad_degree > 0.3:
                    expression_scores["sad"] = min(1, sad_degree * 1.5)
                if abs(eyebrow_diff) > 0.2:
                    expression_scores["confused"] = min(1, abs(eyebrow_diff) * 1.2)
                if all(v < 0.3 for v in expression_scores.values()):
                    expression_scores["neutral"] = 0.7
                expression_type = max(expression_scores, key=expression_scores.get)
                expression_score = float(expression_scores[expression_type])
            except Exception as e:
                expression_type = "neutral"
                expression_score = 0.5
        else:
            expression_type = "neutral"
            expression_score = 0.5
            expression_scores = {
                "happy": 0,
                "surprised": 0,
                "serious": 0,
                "neutral": 1,
                "sad": 0,
                "confused": 0
            }
        eye_focus = safe_score(eye_focus)
        expression_score = safe_score(expression_score)

        # 综合分数（可根据实际需求调整权重）
        final_score = round(
            0.12 * posture_straight +
            0.10 * lean_score +
            0.10 * hand_activity +
            0.08 * hands_visible +
            0.10 * hand_position +
            0.08 * shoulder_twist +
            0.08 * head_tilt +
            0.18 * eye_focus +
            0.14 * expression_scores.get("happy", 0.5), 2
        )

        return jsonify({
            'score': final_score,
            'posture_straight': round(posture_straight, 2),
            'lean_score': round(lean_score, 2),
            'hand_activity': round(hand_activity, 2),
            'hands_visible': hands_visible,
            'hand_position': round(hand_position, 2),
            'shoulder_twist': round(shoulder_twist, 2),
            'head_tilt': round(head_tilt, 2),
            'eye_focus': round(eye_focus, 2),
            'expression': {
                'type': expression_type,
                'score': round(expression_score, 2),
                'all_scores': {k: round(v, 2) for k, v in expression_scores.items()}
            },
            'message': 'ok'
        })

if __name__ == '__main__':
    # 从环境变量获取主机和端口，默认为0.0.0.0:5000
    host = os.environ.get('FLASK_HOST', '0.0.0.0')
    port = int(os.environ.get('FLASK_PORT', 5000))
    app.run(host=host, port=port)

# 添加这一行，让uwsgi能找到application变量
application = app


